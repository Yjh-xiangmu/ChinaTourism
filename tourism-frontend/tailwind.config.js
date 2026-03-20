/** @type {import('tailwindcss').Config} */
export default {
    // 确保这里包含了所有的 vue 和 js 文件
    content: [
        "./index.html",
        "./src/**/*.{vue,js,ts,jsx,tsx}",
    ],
    theme: {
        extend: {
            // 这里就是“新中式”的灵魂配色，之前可能丢了
            colors: {
                'cyan-ink': '#0f4c5c',   // 深青色 (Header背景)
                'cyan-light': '#38a3a5', // 浅青色 (Hover状态)
                'rice-paper': '#fbfaf5', // 米宣纸 (页面大背景)
                'mist': '#e0e1dd',       // 雾灰
                'gold-accent': '#c9a227',// 金色 (点缀)
            },
            fontFamily: {
                serif: ['"Noto Serif SC"', 'serif'], // 宋体
                sans: ['"Noto Sans SC"', 'sans-serif'], // 黑体
            }
        },
    },
    plugins: [],
}