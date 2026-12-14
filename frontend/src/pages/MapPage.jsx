import { useEffect, useMemo, useState } from "react";
import { MapContainer, TileLayer, Marker, Popup, Circle, useMap } from "react-leaflet";
import L from "leaflet";
import "leaflet/dist/leaflet.css";
import markerIcon from "leaflet/dist/images/marker-icon.png";
import markerIcon2x from "leaflet/dist/images/marker-icon-2x.png";
import markerShadow from "leaflet/dist/images/marker-shadow.png";
import useGeolocation from "../hooks/useGeolocation";
import useNearby from "../hooks/useNearby";
import { formatDistance } from "../utils/format";

// Vite changes asset URLs, so Leaflet's default marker images must be set explicitly.
L.Icon.Default.mergeOptions({ iconUrl: markerIcon, iconRetinaUrl: markerIcon2x, shadowUrl: markerShadow });

const DEFAULT_CENTER = { lat: 13.0827, lng: 80.2707 };   // Chennai

function Recenter({ center }) {
  const map = useMap();
  useEffect(() => {
    map.setView([center.lat, center.lng], map.getZoom());
  }, [center.lat, center.lng, map]);
  return null;
}

const MESSAGES = {
  denied: "Location access was blocked, so we are showing businesses near the city centre. You can allow location in your browser settings.",
  unavailable: "We could not get your location, so we are showing businesses near the city centre.",
};

export default function MapPage() {
  const { status, position, request } = useGeolocation();
  const [radiusKm, setRadiusKm] = useState(5);

  const center = useMemo(() => position ?? DEFAULT_CENTER, [position]);
  const { loading, error, items } = useNearby(center, radiusKm);

  return (
    <main style={{ padding: "1rem", fontFamily: "sans-serif", maxWidth: 1100, margin: "0 auto" }}>
      <h1>Businesses near you</h1>

      <div style={{ display: "flex", gap: "1rem", alignItems: "center", flexWrap: "wrap" }}>
        <button onClick={request} disabled={status === "loading"}>
          {status === "loading" ? "Finding you..." : "Use my location"}
        </button>
        <label>
          Radius{" "}
          <select value={radiusKm} onChange={(e) => setRadiusKm(Number(e.target.value))}>
            {[1, 2, 5, 10, 25, 50].map((r) => (
              <option key={r} value={r}>{r} km</option>
            ))}
          </select>
        </label>
      </div>

      {MESSAGES[status] && (
        <p role="status" style={{ background: "#fff4e5", padding: "0.5rem 0.75rem", borderRadius: 4 }}>
          {MESSAGES[status]}
        </p>
      )}
      {error && <p role="alert" style={{ color: "crimson" }}>Error: {error}</p>}

      <div style={{ display: "flex", gap: "1rem", flexWrap: "wrap", marginTop: "1rem" }}>
        <div style={{ flex: "2 1 420px", height: 450 }}>
          <MapContainer center={[center.lat, center.lng]} zoom={13} style={{ height: "100%", width: "100%" }}>
            <TileLayer
              attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
              url="https://tile.openstreetmap.org/{z}/{x}/{y}.png"
            />
            <Recenter center={center} />
            <Circle center={[center.lat, center.lng]} radius={radiusKm * 1000} />
            {items.map(({ business, distanceMeters }) => (
              <Marker key={business.id} position={[business.latitude, business.longitude]}>
                <Popup>
                  <strong>{business.name}</strong><br />
                  {business.city} · {formatDistance(distanceMeters)}<br />
                  Rating {business.averageRating.toFixed(1)}
                </Popup>
              </Marker>
            ))}
          </MapContainer>
        </div>

        <section style={{ flex: "1 1 260px" }} aria-label="Results">
          {loading && <p>Loading...</p>}
          {!loading && !error && items.length === 0 && <p>No businesses within {radiusKm} km. Try a larger radius.</p>}
          <ul style={{ listStyle: "none", padding: 0 }}>
            {items.map(({ business, distanceMeters }) => (
              <li key={business.id} style={{ borderBottom: "1px solid #ddd", padding: "0.5rem 0" }}>
                <strong>{business.name}</strong><br />
                <small>{formatDistance(distanceMeters)} · {business.city}</small>
              </li>
            ))}
          </ul>
        </section>
      </div>
    </main>
  );
}
