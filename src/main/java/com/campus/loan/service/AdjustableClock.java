package com.campus.loan.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

/** Clock whose "today" can be advanced, so overdue/late-fee behaviour can be demonstrated and tested. */
public class AdjustableClock extends Clock {
    private final Clock base;
    private long offsetDays;

    public AdjustableClock(Clock base) { this.base = base; }

    public void advanceDays(long days) { offsetDays += days; }

    public long getOffsetDays() { return offsetDays; }

    @Override public ZoneId getZone() { return base.getZone(); }
    @Override public Clock withZone(ZoneId zone) { return new AdjustableClock(base.withZone(zone)); }
    @Override public Instant instant() { return base.instant().plus(Duration.ofDays(offsetDays)); }
}
