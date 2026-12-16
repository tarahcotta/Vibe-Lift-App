import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { BrowserRouter } from "react-router-dom";
import "./styles.css";
import { isFirebaseConfigured } from "./firebase";
import { App } from "./App";
import { SetupNeeded } from "./pages/SetupNeeded";
import { StoreProvider } from "./store";

createRoot(document.getElementById("root")!).render(
  <StrictMode>
    {isFirebaseConfigured ? (
      <StoreProvider>
        <BrowserRouter>
          <App />
        </BrowserRouter>
      </StoreProvider>
    ) : (
      <SetupNeeded />
    )}
  </StrictMode>,
);
