import React, { useEffect, useState } from "react";
import axios from "axios";
import { useNavigate } from "react-router-dom";
import API_URL from "../api";
import PharDashboardBackButton from "../components/PharDashboardBackButton";
import "./AnalyticsDashboard.css";

export default function AnalyticsDashboard() {
  const navigate = useNavigate();

  const [analytics, setAnalytics] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [showMedicines, setShowMedicines] = useState(false);
  const [showReservations, setShowReservations] = useState(false);

  const [medicines, setMedicines] = useState([]);
  const [reservations, setReservations] = useState([]);

  const [medicinesLoading, setMedicinesLoading] = useState(false);
  const [reservationsLoading, setReservationsLoading] = useState(false);

  const [medicinesError, setMedicinesError] = useState("");
  const [reservationsError, setReservationsError] = useState("");

  const token = sessionStorage.getItem("token");
  const pharmacist = JSON.parse(
    sessionStorage.getItem("pharmacist") || "null"
  );

  useEffect(() => {
    if (!token || !pharmacist) {
      navigate("/pharmacist/login");
      return;
    }

    const fetchAnalytics = async () => {
      try {
        setError("");

        const response = await axios.get(
          `${API_URL}/analytics/dashboard`,
          {
            headers: {
              Authorization: `Bearer ${token}`,
            },
          }
        );

        setAnalytics(response.data);
      } catch (err) {
        console.error("Failed to fetch analytics:", err);
        setError("Unable to load analytics. Please try again.");
      } finally {
        setLoading(false);
      }
    };

    fetchAnalytics();
  }, [token, navigate]); // eslint-disable-line react-hooks/exhaustive-deps

  const fetchMedicines = async () => {
    if (showMedicines) {
      setShowMedicines(false);
      return;
    }

    setShowMedicines(true);

    if (medicines.length > 0) return;

    try {
      setMedicinesLoading(true);
      setMedicinesError("");

      const response = await axios.get(
        `${API_URL}/analytics/medicines`,
        {
          headers: {
            Authorization: `Bearer ${token}`,
          },
        }
      );

      setMedicines(response.data);
    } catch (err) {
      console.error("Failed to fetch medicine details:", err);
      setMedicinesError(
        "Unable to load medicine details. Please try again."
      );
    } finally {
      setMedicinesLoading(false);
    }
  };

  const fetchReservations = async () => {
    if (showReservations) {
      setShowReservations(false);
      return;
    }

    setShowReservations(true);

    if (reservations.length > 0) return;

    try {
      setReservationsLoading(true);
      setReservationsError("");

      const response = await axios.get(
        `${API_URL}/analytics/reservations`,
        {
          headers: {
            Authorization: `Bearer ${token}`,
          },
        }
      );

      setReservations(response.data);
    } catch (err) {
      console.error("Failed to fetch reservation details:", err);
      setReservationsError(
        "Unable to load reservation details. Please try again."
      );
    } finally {
      setReservationsLoading(false);
    }
  };

  const cards = analytics
    ? [
        {
          label: "Total Medicines",
          value: analytics.totalMedicines,
          icon: "\u{1F48A}",
          type: "medicines",
          caption: "Different products registered",
        },
        {
          label: "Total Stock",
          value: analytics.totalStock,
          icon: "\u{1F4E6}",
          type: "stock",
          caption: "Combined quantity across products",
        },
        {
          label: "Low Stock (1–5)",
          value: analytics.lowStockCount,
          icon: "\u{26A0}\u{FE0F}",
          type: "low",
          caption: "Restocking attention recommended",
        },
        {
          label: "Out of Stock",
          value: analytics.outOfStockCount,
          icon: "\u{1F6AB}",
          type: "empty",
          caption: "No quantity currently available",
        },
        {
          label: "Near Expiry",
          value: analytics.nearExpiryCount,
          icon: "\u{231B}",
          type: "expiry",
          caption: "Prioritize timely stock rotation",
        },
        {
          label: "Pending Reservations",
          value: analytics.pendingReservations,
          icon: "\u{1F550}",
          type: "pending",
          caption: "Awaiting pharmacist action",
        },
        {
          label: "Approved Reservations",
          value: analytics.approvedReservations,
          icon: "\u{2714}\u{FE0F}",
          type: "approved",
          caption: "Ready for fulfilment",
        },
      ]
    : [];

  return (
    <div className="analytics-page">
      <main className="analytics-main">
        <header className="analytics-header">
          <div className="analytics-back-row">
            <PharDashboardBackButton />
          </div>

          <div className="analytics-heading-row">
            <div className="analytics-heading-copy">
              <h1>Inventory Analytics</h1>
              <p>Inventory and reservation statistics.</p>
            </div>

            <button
              className="analytics-refresh"
              onClick={() => window.location.reload()}
              disabled={loading}
            >
              <span aria-hidden="true">↻</span> Refresh
            </button>
          </div>
        </header>

        {loading && (
          <p className="analytics-message" role="status">
            Loading your analytics…
          </p>
        )}

        {!loading && error && (
          <div className="analytics-error" role="alert">
            <p>{error}</p>
            <button onClick={() => window.location.reload()}>
              Try again
            </button>
          </div>
        )}

        {!loading && !error && analytics && (
          <>
            <section
              className="analytics-grid"
              aria-label="Inventory statistics"
            >
              {cards.map((card) => (
                <article
                  className={`analytics-card analytics-card-${card.type}`}
                  key={card.label}
                >
                  <div className="analytics-card-top">
                    <span className="analytics-icon" aria-hidden="true">
                      {card.icon}
                    </span>

                    <span className="analytics-card-label">
                      {card.label}
                    </span>
                  </div>

                  <div className="analytics-card-value">
                    {card.value ?? 0}
                  </div>

                  <div className="analytics-card-caption">
                    {card.caption}
                  </div>
                </article>
              ))}
            </section>

            <section className="analytics-section">
              <div className="analytics-section-heading">
                <div>
                  <h2>Inventory Overview</h2>
                  <p>
                    {analytics.totalMedicines === 0
                      ? "No medicines have been added yet."
                      : `${analytics.totalMedicines} medicines · ${analytics.totalStock} units in stock`}
                  </p>
                </div>

                <button
                  type="button"
                  className="analytics-detail-button"
                  onClick={fetchMedicines}
                  aria-expanded={showMedicines}
                >
                  {showMedicines ? "Hide Details" : "View Details"}
                </button>
              </div>

              <div className="analytics-status-list">
                <div className="analytics-status-item">
                  <span className="status-dot status-low" />
                  <span>Low stock</span>
                  <strong>{analytics.lowStockCount}</strong>
                </div>

                <div className="analytics-status-item">
                  <span className="status-dot status-empty" />
                  <span>Out of stock</span>
                  <strong>{analytics.outOfStockCount}</strong>
                </div>

                <div className="analytics-status-item">
                  <span className="status-dot status-expiry" />
                  <span>Near expiry</span>
                  <strong>{analytics.nearExpiryCount}</strong>
                </div>
              </div>

              {showMedicines && (
                <div className="analytics-details">
                  {medicinesLoading && (
                    <p role="status">Loading medicine details...</p>
                  )}

                  {!medicinesLoading && medicinesError && (
                    <div className="analytics-error" role="alert">
                      <p>{medicinesError}</p>
                      <button type="button" onClick={fetchMedicines}>
                        Try again
                      </button>
                    </div>
                  )}

                  {!medicinesLoading &&
                    !medicinesError &&
                    (medicines.length === 0 ? (
                      <p>No medicines found.</p>
                    ) : (
                      <div className="analytics-table-wrapper">
                        <table className="analytics-table">
                          <thead>
                            <tr>
                              <th>Medicine Name</th>
                              <th>Quantity</th>
                              <th>Expiry Date</th>
                              <th>Stock Status</th>
                              <th>Expiry Status</th>
                            </tr>
                          </thead>

                          <tbody>
                            {medicines.map((medicine) => (
                              <tr key={medicine.id}>
                                <td>{medicine.name}</td>
                                <td>{medicine.quantity}</td>
                                <td>{medicine.expiry}</td>

                                <td>
                                  <span
                                    className={`analytics-stock-status analytics-stock-${medicine.stockStatus
                                      .toLowerCase()
                                      .replace(/\s+/g, "-")}`}
                                  >
                                    {medicine.stockStatus}
                                  </span>
                                </td>

                                <td>
                                  <span
                                    className={`analytics-stock-status analytics-stock-${medicine.expiryStatus
                                      .toLowerCase()
                                      .replace(/\s+/g, "-")}`}
                                  >
                                    {medicine.expiryStatus}
                                  </span>
                                </td>
                              </tr>
                            ))}
                          </tbody>
                        </table>
                      </div>
                    ))}
                </div>
              )}
            </section>

            <section className="analytics-section">
              <div className="analytics-section-heading">
                <div>
                  <h2>Reservation Status</h2>
                </div>

                <button
                  type="button"
                  className="analytics-detail-button"
                  onClick={fetchReservations}
                  aria-expanded={showReservations}
                >
                  {showReservations
                    ? "Hide Reservations"
                    : "View Reservations"}
                </button>
              </div>

              <div className="analytics-reservation-summary">
                <div className="analytics-reservation-item">
                  <span className="reservation-indicator pending-indicator" />
                  <span>Pending reservations</span>
                  <strong>{analytics.pendingReservations}</strong>
                </div>

                <div className="analytics-reservation-item">
                  <span className="reservation-indicator approved-indicator" />
                  <span>Approved reservations</span>
                  <strong>{analytics.approvedReservations}</strong>
                </div>
              </div>

              {showReservations && (
                <div className="analytics-details">
                  {reservationsLoading && (
                    <p role="status">
                      Loading reservation details...
                    </p>
                  )}

                  {!reservationsLoading && reservationsError && (
                    <div className="analytics-error" role="alert">
                      <p>{reservationsError}</p>
                      <button
                        type="button"
                        onClick={fetchReservations}
                      >
                        Try again
                      </button>
                    </div>
                  )}

                  {!reservationsLoading &&
                    !reservationsError &&
                    (reservations.length === 0 ? (
                      <p>No reservations found.</p>
                    ) : (
                      <div className="analytics-table-wrapper">
                        <table className="analytics-table">
                          <thead>
                            <tr>
                              <th>Reservation ID</th>
                              <th>Customer</th>
                              <th>Medicine</th>
                              <th>Quantity</th>
                              <th>Status</th>
                              <th>Reserved At</th>
                            </tr>
                          </thead>

                          <tbody>
                            {reservations.map((reservation) => (
                              <tr key={reservation.id}>
                                <td>{reservation.id}</td>
                                <td>{reservation.customerName}</td>
                                <td>{reservation.medicineName}</td>
                                <td>{reservation.quantity}</td>

                                <td>
                                  <span
                                    className={`analytics-reservation-status analytics-reservation-${(
                                      reservation.status || "unknown"
                                    ).toLowerCase()}`}
                                  >
                                    {reservation.status || "UNKNOWN"}
                                  </span>
                                </td>

                                <td>
                                  {reservation.reservedAt
                                    ? new Date(
                                        reservation.reservedAt
                                      ).toLocaleString()
                                    : "—"}
                                </td>
                              </tr>
                            ))}
                          </tbody>
                        </table>
                      </div>
                    ))}
                </div>
              )}
            </section>

            <p className="analytics-footnote">
              Low stock: 1–5 units · Near expiry: 2–30 days remaining.
            </p>
          </>
        )}
      </main>
    </div>
  );
}