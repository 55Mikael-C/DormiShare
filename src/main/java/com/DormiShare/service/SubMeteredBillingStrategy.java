package com.DormiShare.service;

import com.DormiShare.model.Location;
import com.DormiShare.model.Room;
import com.DormiShare.model.Tenant;
import com.DormiShare.model.TenantBillShare;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Case B: sub-metered. Split by each room's consumption first, then by tenant-days inside each room. */
public class SubMeteredBillingStrategy extends AbstractBillingStrategy {

    @Override
    public List<TenantBillShare> allocate(Location loc, LocalDate start, LocalDate end, double totalBill,
                                          Map<String, Double> prev, Map<String, Double> curr) {
        List<TenantBillShare> shares = new ArrayList<>();
        Map<String, Double> consumption = new LinkedHashMap<>();
        double totalCons = 0;
        for (Room room : loc.getRooms()) {
            Double p = prev.get(room.getId());
            Double c = curr.get(room.getId());
            if (p == null || c == null)
                throw new IllegalArgumentException("Missing meter reading for room " + room.getName() + ".");
            if (c < p)
                throw new IllegalArgumentException("Current reading is lower than previous for room " + room.getName() + ".");
            consumption.put(room.getId(), c - p);
            totalCons += c - p;
        }
        if (totalCons <= 0)
            throw new IllegalStateException("Total consumption is zero. Check the meter readings.");

        for (Room room : loc.getRooms()) {
            double cons = consumption.get(room.getId());
            double roomPeso = cons / totalCons * totalBill;
            List<Tenant> tenants = room.getTenants().stream()
                    .filter(t -> stayDays(t, start, end) > 0).toList();
            if (tenants.isEmpty()) {
                if (cons > 0)
                    throw new IllegalStateException("Room " + room.getName() + " used " + cons
                            + " units but has no tenants in this period.");
                continue;
            }
            int billableSum = 0, staySum = 0;
            for (Tenant t : tenants) {
                billableSum += billableDays(t, start, end);
                staySum += stayDays(t, start, end);
            }
            // Edge case: everyone in the room was away. Split by stay days so the room's share isn't lost.
            boolean fallback = billableSum == 0;
            int basis = fallback ? staySum : billableSum;
            for (Tenant t : tenants) {
                int bd = billableDays(t, start, end);
                int weight = fallback ? stayDays(t, start, end) : bd;
                TenantBillShare s = newShare(room, t, bd);
                s.setTotalBasisDays(basis);
                s.setRoomConsumption(cons);
                s.setRoomPesoShare(round2(roomPeso));
                s.setAmountPeso((double) weight / basis * roomPeso);
                shares.add(s);
            }
        }
        return shares;
    }

    @Override
    public String getName() { return "Room sub-meter, then tenant-days"; }
}