package com.DormiShare.service;

import com.DormiShare.model.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class BillingCalculatorService {

    // The two ways of splitting a bill. calculate() picks one at runtime.
    private final BillingStrategy prorated = new ProratedBillingStrategy();
    private final BillingStrategy subMetered = new SubMeteredBillingStrategy();

    public static boolean isSubMetered(Location loc, UtilityType type) {
        return type == UtilityType.ELECTRIC ? loc.isHasElectricSubMeter() : loc.isHasWaterSubMeter();
    }

    public static boolean isActiveOn(Tenant t, LocalDate d) {
        return AbstractBillingStrategy.isStaying(t, d);
    }

    /** Days (inclusive) the tenant lived there within the window, ignoring away periods. */
    public int stayDays(Tenant t, LocalDate start, LocalDate end) {
        return AbstractBillingStrategy.stayDays(t, start, end);
    }

    /** Days the tenant lived there AND was not away. This is what utilities are split on. */
    public int billableDays(Tenant t, LocalDate start, LocalDate end) {
        return AbstractBillingStrategy.billableDays(t, start, end);
    }

    /** Chooses the billing strategy that fits this location and utility. */
    public BillingStrategy strategyFor(Location loc, UtilityType type) {
        return isSubMetered(loc, type) ? subMetered : prorated;
    }

    /**
     * Pure calculation (no side effects), used for the live preview and by commit().
     * prev/curr are roomId -> meter reading; ignored when the utility isn't sub-metered.
     */
    public List<TenantBillShare> calculate(Location loc, UtilityType type, LocalDate start, LocalDate end,
                                           double totalBill, Map<String, Double> prev, Map<String, Double> curr) {
        if (start == null || end == null || end.isBefore(start))
            throw new IllegalArgumentException("Period end must be on or after period start.");
        if (totalBill <= 0)
            throw new IllegalArgumentException("Total bill must be greater than zero.");

        // Polymorphic call: which allocate() runs depends on the strategy object returned.
        List<TenantBillShare> shares = strategyFor(loc, type).allocate(loc, start, end, totalBill, prev, curr);

        // Round to centavos and push any rounding remainder onto the largest share
        // so the shares always add up exactly to the bill.
        double rounded = 0;
        for (TenantBillShare s : shares) {
            s.setAmountPeso(round2(s.getAmountPeso()));
            rounded += s.getAmountPeso();
        }
        double diff = round2(totalBill - rounded);
        if (diff != 0 && !shares.isEmpty()) {
            TenantBillShare biggest = Collections.max(shares, Comparator.comparingDouble(TenantBillShare::getAmountPeso));
            biggest.setAmountPeso(round2(biggest.getAmountPeso() + diff));
        }
        return shares;
    }

    /** Calculates, then records the bill, updates last meter readings, and marks affected tenants' utilities PENDING. */
    public BillRecord commit(Location loc, UtilityType type, LocalDate start, LocalDate end,
                             double totalBill, Map<String, Double> prev, Map<String, Double> curr) {
        List<TenantBillShare> shares = calculate(loc, type, start, end, totalBill, prev, curr);

        BillRecord rec = new BillRecord();
        rec.setType(type);
        rec.setPeriodStart(start);
        rec.setPeriodEnd(end);
        rec.setTotalBillPeso(totalBill);
        rec.setTenantShares(shares);

        if (isSubMetered(loc, type)) {
            rec.getRoomReadings().putAll(curr);
            rec.getRoomPreviousReadings().putAll(prev);
            for (Room room : loc.getRooms()) {
                Double c = curr.get(room.getId());
                if (c == null) continue;
                if (type == UtilityType.ELECTRIC) room.setLastElectricReading(c);
                else room.setLastWaterReading(c);
            }
        }

        Set<String> billed = shares.stream().map(TenantBillShare::getTenantId).collect(Collectors.toSet());
        for (Room room : loc.getRooms())
            for (Tenant t : room.getTenants())
                if (billed.contains(t.getId())) t.setUtilityStatus(PaymentStatus.PENDING);

        loc.getBillHistory().add(rec);
        return rec;
    }

    public static double round2(double v) {
        return AbstractBillingStrategy.round2(v);
    }
}