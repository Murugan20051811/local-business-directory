import { useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import { MapContainer, TileLayer, Marker, Popup, Circle, useMap } from "react-leaflet";
import L from "leaflet";
import "leaflet/dist/leaflet.css";
import markerIcon from "leaflet/dist/images/marker-icon.png";
import markerIcon2x from "leaflet/dist/images/marker-icon-2x.png";
import markerShadow from "leaflet/dist/images/marker-shadow.png";
import useGeolocation from "../hooks/useGeolocation";
import useNearby from "../hooks/useNearby";
import { formatDistance } from "../utils/format";
import { ratingText } from "../utils/price";

// Vite changes asset URLs, so Leaflet's default marker images must be set explicitly.
delete L.Icon.Default.prototype._getIconUrl;
L.Icon.Default.mergeOptions({
  iconUrl: markerIcon,
  iconRetinaUrl: markerIcon2x,
  shadowUrl: markerShadow,
});

const DEFAULT_CENTER = { lat: 13.0827, lng: 80.2707 };   // Chennai

const MESSAGES = {
  denied: "Location access was blocked, so we are showing businesses near the city centre. You can allow location in your browser settings.",
  unavailable: "We could not get your location, so we are showing businesses near the city centre.",
};

function Recenter({ center }) {
  const map = useMap();
  useEffect(() => {
    map.setView([center.lat, center.lng], map.getZoom());
  }, [center.lat, center.lng, map]);
  return null;
}

/** Leaflet measures its box once, so it must be told when the box changes size. */
function KeepSized() {
  const map = useMap();
  useEffect(() => {
    const observer = new ResizeObserver(() => map.invalidateSize());
    observer.observe(map.getContainer());
    return () => observer.disconnect();
  }, [map]);
  return null;
}

export default function MapPage() {
  const { status, position, request } = useGeolocation();
  const [radiusKm, setRadiusKm] = useState(5);

  const center = useMemo(() => position ?? DEFAULT_CENTER, [position]);
  const { loading, error, items } = useNearby(center, radiusKm);

  // Businesses at the same coordinate share one pin.
  const groups = useMemo(() => {
    const byPlace = new Map();
    items.forEach((item) => {
      const { latitude, longitude } = item.business;
      const key = `${latitude},${longitude}`;
      if (!byPlace.has(key)) byPlace.set(key, { key, latitude, longitude, entries: [] });
      byPlace.get(key).entries.push(item);
    });
    return [...byPlace.values()];
  }, [items]);

  return (
    <section>
      <h1>Businesses near you</h1>

      <div className="map-controls">
        <button className="button" type="button" onClick={request} disabled={status === "loading"}>
          {status === "loading" ? "Finding you..." : "Use my location"}
        </button>
        <label className="map-radius">
          Radius
          <select value={radiusKm} onChange={(e) => setRadiusKm(Number(e.target.value))}>
            {[1, 2, 5, 10, 25, 50].map((r) => (
              <option key={r} value={r}>{r} km</option>
            ))}
          </select>
        </label>
      </div>

      {MESSAGES[status] && <p className="message message-notice" role="status">{MESSAGES[status]}</p>}
      {error && <p className="message message-error" role="alert">Error: {error}</p>}

      <div className="map-layout">
        <div className="map-box" role="region" aria-label="Map of nearby businesses">
          <MapContainer center={[center.lat, center.lng]} zoom={13} style={{ height: "100%", width: "100%" }}>
            <TileLayer
              attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
              url="https://tile.openstreetmap.org/{z}/{x}/{y}.png"
            />
            <Recenter center={center} />
            <KeepSized />
            <Circle center={[center.lat, center.lng]} radius={radiusKm * 1000} />
            {groups.map((group) => (
              <Marker key={group.key} position={[group.latitude, group.longitude]}>
                <Popup>
                  <ul className="popup-list">
                    {group.entries.map(({ business, distanceMeters }) => (
                      <li key={business.id}>
                        <Link to={`/businesses/${business.id}`}><strong>{business.name}</strong></Link><br />
                        {business.city} · {formatDistance(distanceMeters)}<br />
                        {ratingText(business)}
                      </li>
                    ))}
                  </ul>
                </Popup>
              </Marker>
            ))}
          </MapContainer>
        </div>

        <section className="map-results" aria-label="Results">
          {loading && <p role="status">Loading...</p>}
          {!loading && !error && items.length === 0 && (
            <p>No businesses within {radiusKm} km. Try a larger radius.</p>
          )}
          <ul className="plain-list">
            {items.map(({ business, distanceMeters }) => (
              <li key={business.id} className="result-row">
                <Link to={`/businesses/${business.id}`}><strong>{business.name}</strong></Link><br />
                <small className="muted">{formatDistance(distanceMeters)} · {business.city}</small>
              </li>
            ))}
          </ul>
        </section>
      </div>
    </section>
  );
}