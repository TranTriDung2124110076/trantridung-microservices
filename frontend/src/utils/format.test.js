import { describe, expect, it } from "vitest";
import { estimateShippingFee, formatAddress } from "./format.js";

describe("delivery display helpers", () => {
  it("estimates the shipping fee using the service base price and package weight", () => {
    expect(estimateShippingFee(30000, 2.5)).toBe(55000);
  });

  it("does not estimate a fee for zero or invalid weight", () => {
    expect(estimateShippingFee(30000, 0)).toBeNull();
    expect(estimateShippingFee(30000, "heavy")).toBeNull();
  });

  it("formats all available address parts", () => {
    expect(formatAddress({ address: "123 Nguyễn Trãi", ward: "Bến Thành", district: "Quận 1", city: "TP HCM" }))
      .toBe("123 Nguyễn Trãi, Bến Thành, Quận 1, TP HCM");
  });
});
