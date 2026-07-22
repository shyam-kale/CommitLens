/** @type {import('tailwindcss').Config} */
export default {
  content: ["./index.html", "./src/**/*.{js,ts,jsx,tsx}"],
  theme: {
    extend: {
      colors: {
        diffadd: "#e6ffec",
        diffaddborder: "#abf2bc",
        diffdel: "#ffebe9",
        diffdelborder: "#ffc9c9",
      },
    },
  },
  plugins: [],
};
