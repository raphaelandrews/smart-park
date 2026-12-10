import { describe, expect, test } from "bun:test";

import {
  licensePlateSchema,
  parkingSpaceFormSchema,
  paymentCreateSchema,
  paymentTimeUpdateSchema,
  registerSchema,
  tariffCreateSchema,
  ticketParkingSpaceSchema,
  ticketTimeUpdateSchema,
  vehicleCreateSchema,
} from "@/lib/validation";

describe("license plates", () => {
  test("normalizes case and separators", () => {
    expect(licensePlateSchema.parse(" abc-1d23 ")).toBe("ABC1D23");
    expect(licensePlateSchema.parse("abc1234")).toBe("ABC1234");
  });

  test("rejects invalid plates", () => {
    expect(licensePlateSchema.safeParse("a10").success).toBe(false);
    expect(licensePlateSchema.safeParse("AB12345").success).toBe(false);
  });
});

describe("vehicle validation", () => {
  test("accepts a complete vehicle", () => {
    const parsed = vehicleCreateSchema.parse({
      licensePlate: "abc1d23",
      model: "HB20",
      color: "Prata",
      vehicleType: "CAR",
    });
    expect(parsed.licensePlate).toBe("ABC1D23");
  });

  test("requires model, color and type", () => {
    const result = vehicleCreateSchema.safeParse({
      licensePlate: "ABC1D23",
      model: "",
      color: "",
      vehicleType: "CAR",
    });
    expect(result.success).toBe(false);
    if (!result.success) {
      expect(result.error.issues.map((issue) => issue.path[0]).sort()).toEqual(["color", "model"]);
    }
  });
});

describe("numeric form inputs", () => {
  test("coerces numeric strings for tariffs", () => {
    const parsed = tariffCreateSchema.parse({
      description: "Padrão",
      firstHourRate: "10",
      additionalHourRate: "5.50",
      toleranceMinutes: "15",
      vehicleType: "",
    });
    expect(parsed.firstHourRate).toBe(10);
    expect(parsed.additionalHourRate).toBe(5.5);
    expect(parsed.toleranceMinutes).toBe(15);
    expect(parsed.vehicleType).toBeNull();
  });

  test("maps a vehicle type and an empty value to the default", () => {
    expect(
      tariffCreateSchema.parse({
        description: "Moto",
        firstHourRate: "6",
        additionalHourRate: "3",
        toleranceMinutes: "10",
        vehicleType: "MOTORCYCLE",
      }).vehicleType,
    ).toBe("MOTORCYCLE");
  });

  test("rejects empty, negative and overly precise values", () => {
    expect(
      tariffCreateSchema.safeParse({
        description: "Padrão",
        firstHourRate: "",
        additionalHourRate: "5",
        toleranceMinutes: "15",
        vehicleType: "",
      }).success,
    ).toBe(false);

    expect(
      tariffCreateSchema.safeParse({
        description: "Padrão",
        firstHourRate: "-1",
        additionalHourRate: "5",
        toleranceMinutes: "15",
        vehicleType: "",
      }).success,
    ).toBe(false);

    expect(
      tariffCreateSchema.safeParse({
        description: "Padrão",
        firstHourRate: "10.999",
        additionalHourRate: "5",
        toleranceMinutes: "15",
        vehicleType: "",
      }).success,
    ).toBe(false);
  });

  test("requires whole minutes", () => {
    expect(
      tariffCreateSchema.safeParse({
        description: "Padrão",
        firstHourRate: "10",
        additionalHourRate: "5",
        toleranceMinutes: "1.5",
        vehicleType: "",
      }).success,
    ).toBe(false);
  });
});

describe("payment validation", () => {
  test("requires a positive ticket ID", () => {
    expect(paymentCreateSchema.parse({ ticketId: "12" }).ticketId).toBe(12);
    expect(paymentCreateSchema.safeParse({ ticketId: "" }).success).toBe(false);
    expect(paymentCreateSchema.safeParse({ ticketId: "0" }).success).toBe(false);
  });
});

describe("parking space validation", () => {
  test("requires a reason only when blocked", () => {
    expect(
      parkingSpaceFormSchema.safeParse({
        code: "A1",
        parkingSpaceTypeId: "1",
        blocked: false,
        blockingReason: "",
      }).success,
    ).toBe(true);

    expect(
      parkingSpaceFormSchema.safeParse({
        code: "A1",
        parkingSpaceTypeId: "1",
        blocked: true,
        blockingReason: "",
      }).success,
    ).toBe(false);
  });
});

describe("registration validation", () => {
  test("requires matching passwords", () => {
    const result = registerSchema.safeParse({
      name: "Motorista",
      email: "motorista@example.com",
      password: "smartpark123",
      confirmPassword: "different123",
    });
    expect(result.success).toBe(false);
    if (!result.success) {
      expect(result.error.issues[0]?.path).toEqual(["confirmPassword"]);
    }
  });
});

describe("ticket time validation", () => {
  test("accepts an exit equal to or after the entry", () => {
    expect(
      ticketTimeUpdateSchema.safeParse({
        entryTime: "2026-11-26T10:00",
        exitTime: "2026-11-26T10:00",
      }).success,
    ).toBe(true);

    expect(
      ticketTimeUpdateSchema.safeParse({
        entryTime: "2026-11-26T10:00",
        exitTime: "2026-11-26T12:00",
      }).success,
    ).toBe(true);
  });

  test("rejects an exit before the entry", () => {
    expect(
      ticketTimeUpdateSchema.safeParse({
        entryTime: "2026-11-26T10:00",
        exitTime: "2026-11-26T09:59",
      }).success,
    ).toBe(false);
  });

  test("allows an empty exit to keep the ticket open", () => {
    expect(
      ticketTimeUpdateSchema.safeParse({
        entryTime: "2026-11-26T10:00",
        exitTime: "",
      }).success,
    ).toBe(true);
  });
});

describe("payment date validation", () => {
  test("requires a payment date", () => {
    expect(paymentTimeUpdateSchema.safeParse({ paymentDateTime: "" }).success).toBe(false);
    expect(paymentTimeUpdateSchema.safeParse({ paymentDateTime: "2026-11-26T11:00" }).success).toBe(
      true,
    );
  });
});

describe("ticket parking space validation", () => {
  test("requires a selected option", () => {
    expect(ticketParkingSpaceSchema.safeParse({ parkingSpaceId: "" }).success).toBe(false);
    expect(ticketParkingSpaceSchema.safeParse({ parkingSpaceId: "none" }).success).toBe(true);
    expect(ticketParkingSpaceSchema.safeParse({ parkingSpaceId: "3" }).success).toBe(true);
  });
});
