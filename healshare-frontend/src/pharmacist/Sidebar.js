
import React from "react";
import { useNavigate } from "react-router-dom";
import PropTypes from "prop-types";
import "./Sidebar.css";

export default function Sidebar({ open, setOpen, notificationCount = 0 }) {
  const navigate = useNavigate();

  const handleLogout = () => {
    navigate("/");
  };

  const navigateTo = (path) => {
    navigate(path);
    setOpen(false);
  };

  return (
    <aside
      className={`ph-sidebar ${open ? "open" : ""}`}
      aria-hidden={!open}
    >
      {open && (
        <button
          className="ph-sidebar-close"
          onClick={() => setOpen(false)}
          aria-label="Close sidebar"
        >
          ✕
        </button>
      )}

      <nav className="ph-side-nav" aria-label="Pharmacist navigation">
        <ul>
          <li
            className="ph-side-item"
            onClick={() => navigateTo("/pharmacist/medicines")}
            role="button"
            tabIndex={0}
            onKeyDown={(e) =>
              e.key === "Enter" && navigateTo("/pharmacist/medicines")
            }
          >
            Medicines
          </li>

          <li
            className="ph-side-item"
            onClick={() => navigateTo("/pharmacist/analytics")}
            role="button"
            tabIndex={0}
            onKeyDown={(e) =>
              e.key === "Enter" && navigateTo("/pharmacist/analytics")
            }
          >
            Analytics
          </li>

          <li
            className="ph-side-item"
            onClick={() => navigateTo("/pharmacist/reservations")}
            role="button"
            tabIndex={0}
            onKeyDown={(e) =>
              e.key === "Enter" && navigateTo("/pharmacist/reservations")
            }
          >
            Reservations
          </li>

          <li
            className="ph-side-item"
            onClick={() => navigateTo("/pharmacist/notifications")}
            role="button"
            tabIndex={0}
            onKeyDown={(e) =>
              e.key === "Enter" && navigateTo("/pharmacist/notifications")
            }
          >
            Notifications
            {notificationCount > 0 && (
              <span
                className="ph-badge"
                aria-label={`${notificationCount} unread notifications`}
              >
                {notificationCount}
              </span>
            )}
          </li>

          <li
            className="ph-side-item ph-logout"
            onClick={handleLogout}
            role="button"
            tabIndex={0}
            onKeyDown={(e) => e.key === "Enter" && handleLogout()}
          >
            Logout
          </li>
        </ul>
      </nav>
    </aside>
  );
}

Sidebar.propTypes = {
  open: PropTypes.bool,
  setOpen: PropTypes.func,
  notificationCount: PropTypes.number,
};
