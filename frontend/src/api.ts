import type { BookingResponse, Hotel, RoomAvailability } from "./types";

export async function fetchHotels(city: string): Promise<Hotel[]> {
  const params = new URLSearchParams();
  if (city) {
    params.set("city", city);
  }
  const res = await fetch(`/api/hotels?${params.toString()}`);
  if (!res.ok) throw new Error("Failed to load hotels");
  return res.json();
}

export async function fetchMapHotels(bounds: [number, number, number, number]): Promise<Hotel[]> {
  const [minLon, minLat, maxLon, maxLat] = bounds;
  const params = new URLSearchParams({
    minLon: String(minLon),
    minLat: String(minLat),
    maxLon: String(maxLon),
    maxLat: String(maxLat)
  });
  const res = await fetch(`/api/hotels/map?${params.toString()}`);
  if (!res.ok) throw new Error("Failed to load map hotels");
  return res.json();
}

export async function fetchAvailability(
  hotelId: number,
  checkIn: string,
  checkOut: string,
  guests: number
): Promise<RoomAvailability[]> {
  const params = new URLSearchParams({
    checkIn,
    checkOut,
    guests: String(guests)
  });
  const res = await fetch(`/api/hotels/${hotelId}/availability?${params.toString()}`);
  if (!res.ok) throw new Error("Failed to load availability");
  return res.json();
}

export async function confirmBooking(payload: {
  roomTypeId: number;
  guestName: string;
  guestEmail: string;
  checkIn: string;
  checkOut: string;
  quantity: number;
  idempotencyKey: string;
}): Promise<BookingResponse> {
  const res = await fetch("/api/bookings/confirm", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload)
  });
  if (!res.ok) {
    try {
      const body = await res.json();
      throw new Error(body.error || `Booking failed (${res.status})`);
    } catch {
      throw new Error(`Booking failed: ${res.status} - ${res.statusText}. Is backend running?`);
    }
  }
  return res.json();
}
