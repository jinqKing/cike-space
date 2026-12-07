// Mock examples only, no real photo files or personal GPS.
const memories=[
{id:"lake",name:"未名湖",date:"2026.10",point:"lake",x:53,y:47,tone:"#b6c1a1"},
{id:"lake2",name:"未名湖 · 秋日",date:"2026.11",point:"lake",x:53,y:47,tone:"#c6b68a"},
{id:"garden",name:"燕南园",date:"2026.04",point:"garden",x:26,y:73,tone:"#aabf9c"},
{id:"tower",name:"博雅塔",date:"2025.12",point:"tower",x:77,y:29,tone:"#a9bec9"},
{id:"unknown",name:"未定位照片",date:"2026.12",point:null,tone:"#c1b6b0"}
];
const labels=["沙盘","图库","漫游","照片","环境","定位"];
function photoArt(m){return '<svg viewBox="0 0 120 80" role="img" aria-label="'+m.name+'示意"><rect width="120" height="80" fill="#c8d9de"/><path d="M0 51Q27 24 53 47T120 38V80H0Z" fill="'+m.tone+'"/><path d="M0 62Q60 49 120 60V80H0Z" fill="#9bb8c1"/><path d="M75 42V23h6v19M70 24h16l-8-8z" fill="#756451"/><path d="M0 80V64Q35 61 60 78" fill="#c8bda6"/></svg>'}
