package io.github.buldr1.blockatlas;

final class MapClock {
    private MapClock() {}

    static int minuteOfDay(long worldTicks) {
        int ticksSinceMidnight = (Math.floorMod(worldTicks, 24000) + 6000) % 24000;
        return ticksSinceMidnight * 60 / 1000;
    }

    static String formatMinute(int minuteOfDay) {
        int hour = minuteOfDay / 60;
        int minute = minuteOfDay % 60;
        return (hour < 10 ? "0" : "") + hour + ":" + (minute < 10 ? "0" : "") + minute;
    }
}
