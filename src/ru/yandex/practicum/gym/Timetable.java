package ru.yandex.practicum.gym;

import java.util.*;

public class Timetable {
    private Map<DayOfWeek, Map<TimeOfDay, Set<String>>> timetable = new HashMap<>();
    private Map<Coach, Integer> coachSessionCount = new HashMap<>();


    Comparator<TimeOfDay> timeOfDayComparator = new Comparator<TimeOfDay>() {
        @Override
        public int compare(TimeOfDay o1, TimeOfDay o2) {
            int hour1 = o1.getHours();
            int hour2 = o2.getHours();

            if (hour1 != hour2) {
                return Integer.compare(hour1, hour2);
            }

            int minutes1 = o1.getMinutes();
            int minutes2 = o2.getMinutes();

            return Integer.compare(minutes1, minutes2);

        }
    };

    public void addNewTrainingSession(TrainingSession trainingSession) {
        DayOfWeek dayOfWeek = trainingSession.getDayOfWeek();
        TimeOfDay timeOfDay = trainingSession.getTimeOfDay();
        Group group = trainingSession.getGroup();
        String groupTitle = group.getTitle();

        if (!timetable.containsKey(dayOfWeek)) {
            timetable.put(dayOfWeek, new TreeMap<>(timeOfDayComparator));
        }

        Map<TimeOfDay, Set<String>> dayMap = timetable.get(dayOfWeek);
        if (!dayMap.containsKey(timeOfDay)) {
            dayMap.put(timeOfDay, new HashSet<>());
        }
        Set<String> timeSet = dayMap.get(timeOfDay);

        timeSet.add(groupTitle);

        Coach coach = trainingSession.getCoach();
        coachSessionCount.put(coach, coachSessionCount.getOrDefault(coach, 0) + 1);

    }

    public Map<TimeOfDay, Set<String>> getTrainingSessionsForDay(DayOfWeek dayOfWeek) {
        if (!timetable.containsKey(dayOfWeek)) {
            return new TreeMap<>(timeOfDayComparator);
        } else {
            return timetable.get(dayOfWeek);
        }
    }

    public Set<String> getTrainingSessionsForDayAndTime(DayOfWeek dayOfWeek, TimeOfDay timeOfDay) {
        Map<TimeOfDay, Set<String>> dayMapWithoutSort = new HashMap<>(timetable.get(dayOfWeek));
        return dayMapWithoutSort.get(timeOfDay);
    }

    public ArrayList<AbstractMap.SimpleEntry<Coach, Integer>> getCountByCoaches() {
        ArrayList<AbstractMap.SimpleEntry<Coach, Integer>> listCoachSessionCount = new ArrayList<>();
        for (Map.Entry<Coach, Integer> entry : coachSessionCount.entrySet()) {
            listCoachSessionCount.add(new AbstractMap.SimpleEntry<>(entry.getKey(), entry.getValue()));
        }

        Comparator<AbstractMap.SimpleEntry<Coach, Integer>> comparator = new Comparator<AbstractMap.SimpleEntry<Coach, Integer>>() {
            @Override
            public int compare(AbstractMap.SimpleEntry<Coach, Integer> o1, AbstractMap.SimpleEntry<Coach, Integer> o2) {
                return o2.getValue().compareTo(o1.getValue());
            }
        };

        Collections.sort(listCoachSessionCount, comparator);

        return listCoachSessionCount;
    }

}