import { createContext, useCallback, useContext, useRef, useState } from "react";

const ToastContext = createContext(null);

// Success/error popups, replacing the JOptionPane popups of the Swing UI.
export function ToastProvider({ children }) {
  const [toasts, setToasts] = useState([]);
  const idRef = useRef(0);

  const push = useCallback((kind, message) => {
    const id = ++idRef.current;
    setToasts((current) => [...current, { id, kind, message }]);
    setTimeout(() => {
      setToasts((current) => current.filter((toast) => toast.id !== id));
    }, 4200);
  }, []);

  const value = {
    success: (message) => push("success", message),
    error: (message) => push("error", message),
  };

  return (
    <ToastContext.Provider value={value}>
      {children}
      <div className="pointer-events-none fixed right-4 top-4 z-50 flex w-80 flex-col gap-2">
        {toasts.map((toast) => (
          <div
            key={toast.id}
            className={`pointer-events-auto rounded-xl px-4 py-3 text-sm font-semibold shadow-lg ring-1 ${
              toast.kind === "success"
                ? "bg-accent-500 text-white ring-accent-600"
                : "bg-rose-500 text-white ring-rose-600"
            }`}
          >
            {toast.kind === "success" ? "✅ " : "⚠️ "}
            {toast.message}
          </div>
        ))}
      </div>
    </ToastContext.Provider>
  );
}

export function useToast() {
  return useContext(ToastContext);
}
