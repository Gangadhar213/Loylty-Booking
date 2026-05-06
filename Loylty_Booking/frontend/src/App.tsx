import { useEffect, useMemo, useRef, useState } from "react";
import { confirmBooking, fetchAvailability, fetchHotels, fetchMapHotels } from "./api";
import MapPanel from "./MapPanel";
import type { Hotel, RoomAvailability } from "./types";

function todayPlus(days: number) {
  const d = new Date();
  d.setDate(d.getDate() + days);
  const year = d.getFullYear();
  const month = String(d.getMonth() + 1).padStart(2, "0");
  const day = String(d.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
}

export default function App() {
  const [city, setCity] = useState("");
  const [hotels, setHotels] = useState<Hotel[]>([]);
  const [focusHotels, setFocusHotels] = useState<Hotel[]>([]);
  const [selectedHotel, setSelectedHotel] = useState<Hotel | null>(null);
  const [checkIn, setCheckIn] = useState(todayPlus(1));
  const [checkOut, setCheckOut] = useState(todayPlus(2));
  const [guests, setGuests] = useState(1);
  const [quantity, setQuantity] = useState(1);
  const [availability, setAvailability] = useState<RoomAvailability[]>([]);
  const [selectedRoomTypeId, setSelectedRoomTypeId] = useState<number | null>(null);
  const [status, setStatus] = useState("Loading hotels...");
  const [isSearching, setIsSearching] = useState(false);
  const [isLoadingRooms, setIsLoadingRooms] = useState(false);
  const [isBooking, setIsBooking] = useState(false);
  const [bookingAttemptKey, setBookingAttemptKey] = useState(() => crypto.randomUUID());
  const [successToast, setSuccessToast] = useState<{ referenceCode: string; total: number } | null>(null);
  const availabilityRequestRef = useRef(0);  
  const toastTimerRef = useRef<ReturnType<typeof setTimeout> | null>(null);

  useEffect(() => {
    fetchHotels("")
      .then((data) => {
        setHotels(data);
        setFocusHotels(data);
        setStatus("Select dates and a hotel marker to book.");
      })
      .catch((e: Error) => setStatus(e.message));
  }, []);

  const selectedRoom = useMemo(
    () => availability.find((a) => a.roomTypeId === selectedRoomTypeId) || null,
    [availability, selectedRoomTypeId]
  );

  useEffect(() => {
    setBookingAttemptKey(crypto.randomUUID());
  }, [selectedHotel?.id, selectedRoomTypeId, checkIn, checkOut, quantity]);

  async function searchByCity() {
    try {
      setIsSearching(true);
      setSelectedHotel(null);
      setAvailability([]);
      setSelectedRoomTypeId(null);
      setStatus("Searching hotels...");
      const data = await fetchHotels(city);
      setHotels(data);
      setFocusHotels(data);
      setStatus(data.length ? `Found ${data.length} hotels.` : "No hotels found for that search.");
    } catch (e) {
      setStatus((e as Error).message);
    } finally {
      setIsSearching(false);
    }
  }

  async function loadAvailability(hotel: Hotel) {
    const requestId = availabilityRequestRef.current + 1;
    availabilityRequestRef.current = requestId;

    setSelectedHotel(hotel);
    setSelectedRoomTypeId(null);
    setAvailability([]);
    setIsLoadingRooms(true);

    if (!hotel.bookable) {
      setStatus("This is an external map listing. It is visible for discovery but not bookable in this demo.");
      setIsLoadingRooms(false);
      return;
    }

    try {
      setStatus(`Loading rooms for ${hotel.name}...`);
      const data = await fetchAvailability(hotel.id, checkIn, checkOut, guests);
      if (availabilityRequestRef.current !== requestId) {
        return;
      }
      setAvailability(data);
      setStatus(data.length ? "Select a room type and guest details." : "No rooms for the selected filters.");
    } catch (e) {
      if (availabilityRequestRef.current !== requestId) {
        return;
      }
      setAvailability([]);
      setStatus((e as Error).message);
    } finally {
      if (availabilityRequestRef.current === requestId) {
        setIsLoadingRooms(false);
      }
    }
  }

  async function onMapBoundsChanged(bounds: [number, number, number, number]) {
    if (city.trim() || isSearching) {
      return;
    }

    try {
      const data = await fetchMapHotels(bounds);
      setHotels(data);
      setStatus(data.length ? `Showing ${data.length} hotels in the current map area.` : "No hotels in the current map area.");
    } catch {
      // Ignore viewport fetch glitches to keep map interactions smooth.
    }
  }

  async function submitBooking(e: React.FormEvent) {
    e.preventDefault();
    if (!selectedRoomTypeId) {
      setStatus("Choose a room type first.");
      return;
    }

    try {
      setIsBooking(true);
      setStatus("Confirming booking...");
      const response = await confirmBooking({
        roomTypeId: selectedRoomTypeId,
        guestName: "Guest",
        guestEmail: "guest@loyalty.local",
        checkIn,
        checkOut,
        quantity,
        idempotencyKey: bookingAttemptKey
      });
      setStatus(`✓ Booking confirmed! Reference: ${response.referenceCode}`);
      if (toastTimerRef.current) clearTimeout(toastTimerRef.current);
      setSuccessToast({ referenceCode: response.referenceCode, total: Number(response.totalPrice) });
      toastTimerRef.current = setTimeout(() => setSuccessToast(null), 5000);
      setSelectedRoomTypeId(null);
      setBookingAttemptKey(crypto.randomUUID());
      if (selectedHotel) {
        await loadAvailability(selectedHotel);
      }
    } catch (e) {
      const errorMsg = (e as Error).message;
      setStatus(`✗ Booking failed: ${errorMsg}`);
      console.error("Booking error:", e);
    } finally {
      setIsBooking(false);
    }
  }

  return (
    <main className="page">
      {successToast && (
        <div className="toast-success" role="status">
          <span className="toast-icon">✓</span>
          <div>
            <div className="toast-title">Booking Confirmed!</div>
            <div className="toast-body">Reference: <strong>{successToast.referenceCode}</strong> &nbsp;|&nbsp; Total: Rs {successToast.total}</div>
          </div>
          <button className="toast-close" onClick={() => setSuccessToast(null)}>✕</button>
        </div>
      )}
      <section className="hero">
        <p className="eyebrow">Loyalty Booking Platform</p>
        <h1>Find and book hotels straight from the map</h1>
      </section>

      <section className="toolbar card">
        <input value={city} onChange={(e) => setCity(e.target.value)} placeholder="City (optional)" disabled={isSearching} />
        <input type="date" value={checkIn} onChange={(e) => setCheckIn(e.target.value)} disabled={isSearching} />
        <input type="date" value={checkOut} onChange={(e) => setCheckOut(e.target.value)} disabled={isSearching} />
        <input type="number" min={1} value={guests} onChange={(e) => setGuests(Number(e.target.value))} placeholder="Guests" disabled={isSearching} />
        <button onClick={searchByCity} disabled={isSearching}>{isSearching ? "Searching..." : "Search"}</button>
      </section>

      <section className="content blocked-section">
        {isSearching && (
          <div className="loading-blocker" role="status" aria-live="polite">
            <div className="spinner" />
            <span>Searching hotels...</span>
          </div>
        )}

        <div className="card left">
          <h2>Map View</h2>
          <MapPanel
            hotels={hotels}
            focusHotels={focusHotels}
            selectedHotelId={selectedHotel?.id ?? null}
            onSelectHotel={loadAvailability}
            onBoundsChanged={onMapBoundsChanged}
          />
        </div>

        <div className="card right panel-shell">
          {isLoadingRooms && (
            <div className="panel-loading" role="status" aria-live="polite">
              <div className="spinner" />
              <span>Loading room availability...</span>
            </div>
          )}

          {isBooking && (
            <div className="panel-loading" role="status" aria-live="polite">
              <div className="spinner" />
              <span>Processing your booking...</span>
            </div>
          )}

          <h2>{selectedHotel ? selectedHotel.name : "Select a hotel"}</h2>
          {selectedHotel && <p>{selectedHotel.address}</p>}
          {selectedHotel && <p className="meta">Source: {selectedHotel.source} | {selectedHotel.bookable ? "Bookable" : "Map-only"}</p>}

          <div className="availability">
            {!isLoadingRooms && availability.map((room) => (
              <button
                className={room.roomTypeId === selectedRoomTypeId ? "room active" : "room"}
                key={room.roomTypeId}
                onClick={() => setSelectedRoomTypeId(room.roomTypeId)}
                disabled={isBooking}
              >
                <span>{room.roomTypeName}</span>
                <span>Capacity {room.capacity}</span>
                <span>Rs. {room.pricePerNight}/night</span>
                <span>{room.minAvailableRooms} left</span>
              </button>
            ))}
          </div>

          <form onSubmit={submitBooking} className="booking-form">
            <button type="submit" disabled={isLoadingRooms || isBooking || !selectedHotel?.bookable || !selectedRoom || selectedRoom.minAvailableRooms < quantity}>
              {isBooking ? "Booking..." : "Confirm booking"}
            </button>
          </form>
        </div>
      </section>

      <p className="status">{status}</p>
    </main>
  );
}
