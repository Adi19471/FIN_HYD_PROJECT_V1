// Centralized API base URL for the app.
//  - VITE_API_BASE set (e.g. .env.production for Firebase -> Render): use it.
//  - `npm run dev`: the backend on this PC (localhost:8881).
//  - Office build (`npm run build:jar`): port 8881 on the same PC the browser
//    opened, so other PCs on the network work (http://<server-ip>:5173 or :8881).
const fromEnv = import.meta.env.VITE_API_BASE;

export const API_BASE =
  fromEnv ||
  (import.meta.env.DEV
    ? "http://localhost:8881/balaji-finance"
    : `${window.location.protocol}//${window.location.hostname}:8881/balaji-finance`);

export default API_BASE;
