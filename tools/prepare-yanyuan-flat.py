"""Build the tabletop and its hit geometry from the included ODbL data snapshot."""

import argparse
import io
import json
import math
import struct
from pathlib import Path

import mapbox_earcut
import numpy as np
from PIL import Image, ImageDraw, ImageFont


DEPTH_METRES = 1.15
BOARD_HEIGHT = 0.005  # 5 mm visual backing; the map should read as a sheet, not a block.
BACKGROUND = "#e5e9e5"
LABELS = {
    "未名湖": "未名湖",
    "北大西门": "西门",
    "博雅塔": "博雅塔",
    "老化学楼": "老化学楼",
    "理科教学楼（黄廷方楼）": "理科教学楼",
    "燕南食堂": "燕南食堂",
    "百周年纪念讲堂": "百周年纪念讲堂",
    "智华楼": "智华楼",
}


def load_map(data_dir):
    config = json.loads((data_dir / "render-config.json").read_text(encoding="utf-8"))
    base = json.loads((data_dir / "basemap.geojson").read_text(encoding="utf-8"))
    return config, base["features"]


def layout(bounds):
    west, south, east, north = bounds
    longitude_scale = math.cos(math.radians((south + north) / 2))
    width = DEPTH_METRES * (east - west) * longitude_scale / (north - south)
    width = round(width + 0.15, 4)
    useful_depth = DEPTH_METRES - 0.12

    def project(lon_lat):
        lon, lat = lon_lat[:2]
        return (
            round((lon - (west + east) / 2) * longitude_scale * useful_depth / (north - south), 6),
            round(((south + north) / 2 - lat) * useful_depth / (north - south), 6),
        )

    return width, project


def draw_map(features, palette, width, project, font_path):
    pixels_per_metre = 1600 / DEPTH_METRES
    image = Image.new("RGB", (round(width * pixels_per_metre), 1600), BACKGROUND)
    draw = ImageDraw.Draw(image)

    def pixel(point):
        x, z = project(point)
        return (x + width / 2) * pixels_per_metre, (z + DEPTH_METRES / 2) * pixels_per_metre

    def draw_polygon(rings, fill, stroke, stroke_width):
        outer, *holes = [[pixel(p) for p in ring] for ring in rings]
        if not holes:
            draw.polygon(outer, fill=fill, outline=stroke, width=stroke_width)
            return
        mask = Image.new("L", image.size)
        coverage = ImageDraw.Draw(mask)
        coverage.polygon(outer, fill=255)
        for hole in holes:
            coverage.polygon(hole, fill=0)
        image.paste(fill, (0, 0, *image.size), mask)
        for ring in [outer, *holes]:
            draw.polygon(ring, outline=stroke, width=stroke_width)

    groups = {}
    for feature in features:
        groups.setdefault(feature["properties"]["layer"], []).append(feature)

    for layer, fill, stroke in (
        ("boundary", "#f5f1e6", "#b4c0af"),
        ("greenery", palette["greenery"], "#c9d4bd"),
        ("water", palette["water"], "#91b7c3"),
        ("sports", palette["sports"], "#9aaa8b"),
    ):
        for feature in groups.get(layer, []):
            draw_polygon(feature["geometry"]["coordinates"], fill, stroke, 2)

    for feature in groups["roads"]:
        geometry = feature["geometry"]
        lines = geometry["coordinates"]
        if geometry["type"] == "LineString":
            lines = [lines]
        major = feature["properties"].get("highway") in {"primary", "secondary", "tertiary", "residential"}
        for line in lines:
            vertices = [pixel(p) for p in line]
            draw.line(vertices, fill=palette["road"], width=8 if major else 4, joint="curve")
            if major:
                draw.line(vertices, fill="#fcf9f0", width=5, joint="curve")

    buildings = []
    for feature in groups["buildings"]:
        properties = feature["properties"]
        rings = feature["geometry"]["coordinates"]
        fill = palette.get(properties.get("category"), palette["building"])
        draw_polygon(rings, fill, palette["outline"], 2)
        if name := properties.get("name"):
            buildings.append(building_record(name, rings, project))

    labels = ImageFont.truetype(font_path, 24)
    for feature in groups["water"] + groups["buildings"]:
        name = feature["properties"].get("name")
        if name not in LABELS:
            continue
        outline = feature["geometry"]["coordinates"][0]
        points = [pixel(p) for p in outline]
        x = (min(p[0] for p in points) + max(p[0] for p in points)) / 2
        y = (min(p[1] for p in points) + max(p[1] for p in points)) / 2
        draw.text((x, y), LABELS[name], font=labels, fill="#293e36", anchor="mm",
                  stroke_width=3, stroke_fill="#f8f8ec")

    compass_x = image.width - 55
    draw.text((compass_x, 38), "北", font=labels, fill="#374c44", anchor="mm")
    draw.polygon([(compass_x, 55), (compass_x - 10, 80), (compass_x + 10, 80)], fill="#374c44")
    draw.text((image.width - 32, image.height - 34), "© OpenStreetMap contributors",
              font=ImageFont.truetype(font_path, 17), fill="#57635e", anchor="rm")
    return image, buildings


def building_record(name, rings, project):
    vertices = []
    ends = []
    for ring in rings:
        vertices.extend(project(p) for p in ring[:-1])
        ends.append(len(vertices))
    points = np.array(vertices, dtype=np.float64)
    indices = mapbox_earcut.triangulate_float64(points, np.array(ends, dtype=np.uint32)).tolist()
    if not indices:
        raise ValueError(f"No triangles in {name}")
    for start in range(0, len(indices), 3):
        a, b, c = (vertices[i] for i in indices[start:start + 3])
        if (b[0] - a[0]) * (c[1] - a[1]) > (b[1] - a[1]) * (c[0] - a[0]):
            indices[start + 1], indices[start + 2] = indices[start + 2], indices[start + 1]
    return {"name": name, "vertices": vertices, "indices": indices}


def write_board(path, map_image, width):
    """A thin 3D backing with one north-up, textured face."""
    x, z = width / 2, DEPTH_METRES / 2
    corners = [(-x, -z), (-x, z), (x, z), (x, -z)]
    positions = [(a, BOARD_HEIGHT, b) for a, b in corners] + [(a, 0, b) for a, b in corners]
    uvs = [(0, 0), (0, 1), (1, 1), (1, 0)] * 2
    sides = [4, 6, 5, 4, 7, 6]
    for i in range(4):
        j = (i + 1) % 4
        sides.extend((i, i + 4, j + 4, i, j + 4, j))

    binary, views, accessors = bytearray(), [], []

    def add_view(blob):
        binary.extend(bytes(-len(binary) % 4))
        views.append({"buffer": 0, "byteOffset": len(binary), "byteLength": len(blob)})
        binary.extend(blob)
        return len(views) - 1

    def add_accessor(blob, count, component_type, kind, **bounds):
        accessors.append({"bufferView": add_view(blob), "count": count,
                          "componentType": component_type, "type": kind, **bounds})
        return len(accessors) - 1

    position = add_accessor(struct.pack("<24f", *(v for p in positions for v in p)),
                            8, 5126, "VEC3", min=[-x, 0, -z], max=[x, BOARD_HEIGHT, z])
    uv = add_accessor(struct.pack("<16f", *(v for p in uvs for v in p)), 8, 5126, "VEC2")
    face = add_accessor(struct.pack("<6H", 0, 1, 2, 0, 2, 3), 6, 5123, "SCALAR")
    edge = add_accessor(struct.pack(f"<{len(sides)}H", *sides), len(sides), 5123, "SCALAR")
    image = io.BytesIO()
    # Use power-of-two storage and a single, linearly sampled texture level.
    map_image.resize((2048, 2048), Image.Resampling.LANCZOS).save(image, format="PNG", optimize=True)
    image_view = add_view(image.getvalue())
    binary.extend(bytes(-len(binary) % 4))
    unlit = {"KHR_materials_unlit": {}}
    document = {
        "asset": {"version": "2.0", "generator": "Cike Yanyuan 2D tabletop"},
        "extensionsUsed": ["KHR_materials_unlit"],
        "scene": 0,
        "scenes": [{"nodes": [0]}],
        "nodes": [{"mesh": 0}],
        "meshes": [{"primitives": [
            {"attributes": {"POSITION": position, "TEXCOORD_0": uv}, "indices": face, "material": 0},
            {"attributes": {"POSITION": position}, "indices": edge, "material": 1},
        ]}],
        "materials": [
            {"pbrMetallicRoughness": {"baseColorTexture": {"index": 0}}, "extensions": unlit},
            {"pbrMetallicRoughness": {"baseColorFactor": [0.16, 0.23, 0.20, 1]},
             "extensions": unlit, "doubleSided": True},
        ],
        "textures": [{"source": 0, "sampler": 0}],
        "samplers": [{"wrapS": 33071, "wrapT": 33071, "magFilter": 9729, "minFilter": 9729}],
        "images": [{"bufferView": image_view, "mimeType": "image/png"}],
        "buffers": [{"byteLength": len(binary)}],
        "bufferViews": views,
        "accessors": accessors,
    }
    metadata = json.dumps(document, separators=(",", ":")).encode()
    metadata += b" " * (-len(metadata) % 4)
    with path.open("wb") as stream:
        stream.write(struct.pack("<4sII", b"glTF", 2, 28 + len(metadata) + len(binary)))
        stream.write(struct.pack("<I4s", len(metadata), b"JSON"))
        stream.write(metadata)
        stream.write(struct.pack("<I4s", len(binary), b"BIN\0"))
        stream.write(binary)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("data", type=Path)
    parser.add_argument("output", type=Path)
    parser.add_argument("--font", required=True, help="Path to a locally installed font covering Chinese and Latin text")
    args = parser.parse_args()
    config, features = load_map(args.data)
    width, project = layout(config["arrivalBounds"])
    image, buildings = draw_map(features, config["palette"], width, project, args.font)
    args.output.mkdir(parents=True, exist_ok=True)
    write_board(args.output / "yanyuan-flat.glb", image, width)
    index = {"width": width, "depth": DEPTH_METRES, "surface": BOARD_HEIGHT, "buildings": buildings}
    (args.output / "yanyuan-flat-buildings.json").write_text(
        json.dumps(index, ensure_ascii=False, separators=(",", ":")) + "\n", encoding="utf-8"
    )
    print(f"{len(buildings)} named buildings, {image.width} × {image.height} px")


if __name__ == "__main__":
    main()
