/** @type {import('tailwindcss').Config} */
module.exports = {
  content: [
    "./frontend/pages/**/*.html",
    "./frontend/js/**/*.js"
  ],
  theme: {
    extend: {
      colors: {
        primary: "#16A34A",      // Green-600
        secondary: "#22C55E",    // Green-500
        accent: "#F59E0B",       // Amber-500
        background: "#F8FAFC",   // Slate-50
        card: "#FFFFFF",
        text: "#1F2937"          // Slate-800
      },
      fontFamily: {
        sans: ["Poppins", "Inter", "sans-serif"]
      }
    },
  },
  plugins: [],
}
