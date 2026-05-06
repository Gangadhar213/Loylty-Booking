export type Hotel = {
  id: number;
  name: string;
  city: string;
  address: string;
  latitude: number;
  longitude: number;
  rating: number;
  startingPrice: number | null;
  bookable: boolean;
  source: string;
};

export type RoomAvailability = {
  roomTypeId: number;
  roomTypeName: string;
  capacity: number;
  pricePerNight: number;
  minAvailableRooms: number;
};

export type BookingResponse = {
  referenceCode: string;
  status: string;
  totalPrice: number;
};
