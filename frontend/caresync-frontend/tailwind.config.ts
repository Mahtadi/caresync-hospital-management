import type { Config } from "tailwindcss";
const config: Config = {
  content: ["./app/**/*.{js,ts,jsx,tsx}", "./components/**/*.{js,ts,jsx,tsx}"],
  theme: { extend: { colors: {
    care: { blue: "#0866D5", navy: "#102B50", pale: "#DCEBFF", bg: "#F3F7FF", cyan: "#29B6C8", ink: "#102344" }
  }, boxShadow: { soft: "0 18px 50px rgba(16,43,80,.08)" } } },
  plugins: []
};
export default config;
