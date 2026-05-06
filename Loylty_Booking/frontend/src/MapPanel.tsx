import { useEffect, useRef } from "react";
import { MapContainer, Marker, Popup, TileLayer, useMap, useMapEvents } from "react-leaflet";
import L from "leaflet";
import type { Hotel } from "./types";

type Props = {
  hotels: Hotel[];
  focusHotels: Hotel[];
  selectedHotelId: number | null;
  onSelectHotel: (hotel: Hotel) => void;
  onBoundsChanged: (bounds: [number, number, number, number]) => void;
};

function getMarkerIcon(hotel: Hotel, isSelected: boolean) {
  const label = hotel.startingPrice ? `Rs ${hotel.startingPrice}` : hotel.bookable ? "Book" : "View";
  const background = isSelected ? "#14323f" : hotel.bookable ? "#f29e38" : "#2f8f7c";
  const textColor = isSelected ? "#ffffff" : "#1b1b1b";

  return L.divIcon({
    className: "price-pin-wrapper",
    html: `<div style="display:flex;flex-direction:column;align-items:center;transform:translateY(-8px);">
      <div style="background:${background};color:${textColor};padding:6px 10px;border-radius:999px;border:2px solid rgba(255,255,255,0.95);font-weight:700;font-size:12px;box-shadow:0 8px 18px rgba(0,0,0,0.18);white-space:nowrap;">${label}</div>
      <div style="width:12px;height:12px;background:${background};transform:rotate(45deg);margin-top:-6px;border-right:2px solid rgba(255,255,255,0.95);border-bottom:2px solid rgba(255,255,255,0.95);"></div>
    </div>`,
    iconSize: [72, 40],
    iconAnchor: [36, 40],
    popupAnchor: [0, -36]
  });
}

function BoundsReporter({ onBoundsChanged }: { onBoundsChanged: Props["onBoundsChanged"] }) {
  const map = useMap();
  const boundsTimeoutRef = useRef<ReturnType<typeof setTimeout> | null>(null);
  const lastBoundsRef = useRef<string>("");

  const debouncedBoundsChange = (bounds: [number, number, number, number]) => {
    const boundsStr = bounds.join(",");
    if (boundsStr === lastBoundsRef.current) return;
    lastBoundsRef.current = boundsStr;
    onBoundsChanged(bounds);
  };

  useEffect(() => {
    const bounds = map.getBounds();
    debouncedBoundsChange([bounds.getWest(), bounds.getSouth(), bounds.getEast(), bounds.getNorth()]);
  }, []);

  useMapEvents({
    moveend: (e: L.LeafletEvent) => {
      if (boundsTimeoutRef.current) {
        clearTimeout(boundsTimeoutRef.current);
      }
      boundsTimeoutRef.current = setTimeout(() => {
        const b = e.target.getBounds();
        debouncedBoundsChange([b.getWest(), b.getSouth(), b.getEast(), b.getNorth()]);
      }, 400);
    }
  });
  return null;
}

function MapFocusController({ focusHotels }: { focusHotels: Hotel[] }) {
  const map = useMap();

  useEffect(() => {
    if (!focusHotels.length) {
      return;
    }

    if (focusHotels.length === 1) {
      map.setView([focusHotels[0].latitude, focusHotels[0].longitude], 13, {
        animate: true
      });
      return;
    }

    const bounds = L.latLngBounds(
      focusHotels.map((hotel) => [hotel.latitude, hotel.longitude] as [number, number])
    );
    map.fitBounds(bounds, {
      padding: [40, 40],
      animate: true,
      maxZoom: 12
    });
  }, [focusHotels, map]);

  return null;
}

export default function MapPanel({ hotels, focusHotels, selectedHotelId, onSelectHotel, onBoundsChanged }: Props) {
  return (
    <MapContainer center={[20.5937, 78.9629]} zoom={5} scrollWheelZoom className="map-box">
      <TileLayer
        attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
        url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
      />
      <MapFocusController focusHotels={focusHotels} />
      <BoundsReporter onBoundsChanged={onBoundsChanged} />
      {hotels.map((hotel) => (
        <Marker
          key={hotel.id}
          position={[hotel.latitude, hotel.longitude]}
          icon={getMarkerIcon(hotel, selectedHotelId === hotel.id)}
          eventHandlers={{ click: () => onSelectHotel(hotel) }}
        >
          <Popup>
            <strong>{hotel.name}</strong>
            <br />
            {hotel.city}
            <br />
            {hotel.startingPrice ? `From Rs ${hotel.startingPrice}` : "Price unavailable"}
            <br />
            Source: {hotel.source}
            <br />
            {hotel.rating > 0 ? `Rating: ${hotel.rating}` : "Rating: N/A"}
            <br />
            {hotel.bookable
              ? selectedHotelId === hotel.id
                ? "Selected"
                : "Click marker to select"
              : "Map-only listing (not bookable in demo)"}
          </Popup>
        </Marker>
      ))}
    </MapContainer>
  );
}
