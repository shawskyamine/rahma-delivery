/** @type {import('tailwindcss').Config} */
module.exports = {
  content: ["./App.{js,ts,tsx}", "./src/**/*.{js,ts,tsx}"],
  presets: [require("nativewind/preset")],
  theme: {
    extend: {
      colors: {
        rahma: {
          green:    "#173F35",
          offwhite: "#F7F5EF",
          navy:     "#203B59",
          sage:     "#A8BDAF",
          lime:     "#9AF03A",

        },
        status: {
          success: "#2F7D5B",
          warning: "#C98A1B",
          danger:  "#B3423A",
        },
      },
    },
  },
  plugins: [],
};