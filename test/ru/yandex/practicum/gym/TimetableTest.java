package ru.yandex.practicum.gym;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class TimetableTest {

    @Test
    void testGetTrainingSessionsForDaySingleSession() {
        Timetable timetable = new Timetable();
        Group group = new Group("Акробатика для детей", Age.CHILD, 60);
        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");
        TrainingSession singleTrainingSession = new TrainingSession(group, coach,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));
        timetable.addNewTrainingSession(singleTrainingSession);


        Map<TimeOfDay, Set<String>> mondaySessions = timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY);
        assertEquals(1, mondaySessions.size()); // За понедельник — одно занятие
        assertTrue(mondaySessions.containsKey(new TimeOfDay(13, 0)));

        Map<TimeOfDay, Set<String>> tuesdaySessions = timetable.getTrainingSessionsForDay(DayOfWeek.TUESDAY);
        assertTrue(tuesdaySessions.isEmpty()); // За вторник — занятий нет
    }

    @Test
    void testGetTrainingSessionsForDayMultipleSessions() {
        Timetable timetable = new Timetable();

        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");

        Group groupAdult = new Group("Акробатика для взрослых", Age.ADULT, 90);
        TrainingSession thursdayAdultTrainingSession = new TrainingSession(groupAdult, coach,
                DayOfWeek.THURSDAY, new TimeOfDay(20, 0));
        timetable.addNewTrainingSession(thursdayAdultTrainingSession);

        Group groupChild = new Group("Акробатика для детей", Age.CHILD, 60);
        TrainingSession mondayChildTrainingSession = new TrainingSession(groupChild, coach,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));
        TrainingSession thursdayChildTrainingSession = new TrainingSession(groupChild, coach,
                DayOfWeek.THURSDAY, new TimeOfDay(13, 0));
        TrainingSession saturdayChildTrainingSession = new TrainingSession(groupChild, coach,
                DayOfWeek.SATURDAY, new TimeOfDay(10, 0));

        timetable.addNewTrainingSession(mondayChildTrainingSession);
        timetable.addNewTrainingSession(thursdayChildTrainingSession);
        timetable.addNewTrainingSession(saturdayChildTrainingSession);


        Map<TimeOfDay, Set<String>> mondaySessions = timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY);
        assertEquals(1, mondaySessions.size()); // За понедельник — одно занятие
        assertTrue(mondaySessions.containsKey(new TimeOfDay(13, 0)));

        Map<TimeOfDay, Set<String>> thursdaySessions = timetable.getTrainingSessionsForDay(DayOfWeek.THURSDAY);
        assertEquals(2, thursdaySessions.size()); // За четверг — два занятия
        assertTrue(thursdaySessions.containsKey(new TimeOfDay(13, 0)));
        assertTrue(thursdaySessions.containsKey(new TimeOfDay(20, 0)));

        Map<TimeOfDay, Set<String>> tuesdaySessions = timetable.getTrainingSessionsForDay(DayOfWeek.TUESDAY);
        assertTrue(tuesdaySessions.isEmpty()); // За вторник — занятий нет
    }

    @Test
    void testGetTrainingSessionsForDayAndTime() {
        Timetable timetable = new Timetable();
        Group group = new Group("Акробатика для детей", Age.CHILD, 60);
        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");
        TrainingSession singleTrainingSession = new TrainingSession(group, coach,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));
        timetable.addNewTrainingSession(singleTrainingSession);


        Set<String> resultAt1300 = timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY, new TimeOfDay(13, 0));
        assertNotNull(resultAt1300);
        assertEquals(1, resultAt1300.size());
        assertTrue(resultAt1300.contains("Акробатика для детей")); // Проверяем, что группа есть в результате

        Set<String> resultAt1400 = timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY, new TimeOfDay(14, 0));
        assertNull(resultAt1400); // В 14:00 занятий нет — метод должен вернуть null
    }

    @Test
    void shouldNotDuplicateSessionsWhenAddingSameTrainingSession() {
        Timetable timetable = new Timetable();
        Group group = new Group("Акробатика для детей", Age.CHILD, 60);
        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");
        TrainingSession session = new TrainingSession(group, coach,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));


        timetable.addNewTrainingSession(session);
        timetable.addNewTrainingSession(session); // Повторное добавление


        Set<String> sessionsAt1300 = timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY, new TimeOfDay(13, 0));
        assertEquals(1, sessionsAt1300.size()); // Должна быть только одна запись
    }

    @Test
    void shouldSortTrainingSessionsByTimeCorrectly() {
        Timetable timetable = new Timetable();

        Group group1 = new Group("Занятие 1", Age.ADULT, 90);
        Group group2 = new Group("Занятие 2", Age.ADULT, 60);

        Coach coach = new Coach("Иванов", "Иван", "Иванович");

        TrainingSession session1 = new TrainingSession(group1, coach, DayOfWeek.FRIDAY, new TimeOfDay(14, 30));
        TrainingSession session2 = new TrainingSession(group2, coach, DayOfWeek.FRIDAY, new TimeOfDay(15, 10)); // Позже

        timetable.addNewTrainingSession(session1);
        timetable.addNewTrainingSession(session2);


        Map<TimeOfDay, Set<String>> fridaySessions = timetable.getTrainingSessionsForDay(DayOfWeek.FRIDAY);


        assertEquals(2, fridaySessions.size());

        int i = 0;
        for (TimeOfDay time : fridaySessions.keySet()) {
            if (i == 0) {
                assertEquals(new TimeOfDay(14, 30), time); // Первое — раньше
            } else {
                assertEquals(new TimeOfDay(15, 10), time); // Второе — позже
            }
            i++;
        }
    }

    @Test
    void testMultipleGroupsAtSameTime() {
        Timetable timetable = new Timetable();

        Group group1 = new Group("Йога для начинающих", Age.ADULT, 60);
        Group group2 = new Group("Продвинутая йога", Age.ADULT, 90);

        Coach coach = new Coach("Сидоров", "Андрей", "Викторович");

        TrainingSession session1 = new TrainingSession(group1, coach,
                DayOfWeek.WEDNESDAY, new TimeOfDay(18, 30));
        TrainingSession session2 = new TrainingSession(group2, coach,
                DayOfWeek.WEDNESDAY, new TimeOfDay(18, 30)); // То же время

        timetable.addNewTrainingSession(session1);
        timetable.addNewTrainingSession(session2);

        Set<String> sessions = timetable.getTrainingSessionsForDayAndTime(DayOfWeek.WEDNESDAY, new TimeOfDay(18, 30));
        assertNotNull(sessions);
        assertEquals(2, sessions.size());
        assertTrue(sessions.contains("Йога для начинающих"));
        assertTrue(sessions.contains("Продвинутая йога"));
    }

    @Test
    void testGetCountByCoachesSingleCoach() {
        Timetable timetable = new Timetable();
        Coach coach = new Coach("Иванов", "Иван", "Иванович");
        Group group = new Group("Акробатика для детей", Age.CHILD, 60);
        TrainingSession session = new TrainingSession(group, coach, DayOfWeek.MONDAY, new TimeOfDay(13, 0));
        timetable.addNewTrainingSession(session);

        ArrayList<AbstractMap.SimpleEntry<Coach, Integer>> result = timetable.getCountByCoaches();

        assertEquals(1, result.size());
        AbstractMap.SimpleEntry<Coach, Integer> entry = result.get(0);
        assertEquals(coach, entry.getKey());
        assertEquals(1, entry.getValue().intValue());
    }
    @Test
    void testGetCountByCoachesSorting() {
        Timetable timetable = new Timetable();

        Coach coach1 = new Coach("Петров", "Пётр", "Петрович");
        Coach coach2 = new Coach("Сидоров", "Сидор", "Сидорович");

        // Добавляем занятия для первого тренера (3 занятия)
        for (int i = 0; i < 3; i++) {
            Group group = new Group("Занятие " + i, Age.ADULT, 60);
            TrainingSession session = new TrainingSession(group, coach1, DayOfWeek.MONDAY, new TimeOfDay(13 + i, 0));
            timetable.addNewTrainingSession(session);
        }

        // Добавляем занятия для второго тренера (2 занятия)
        for (int i = 0; i < 2; i++) {
            Group group = new Group("Другое занятие " + i, Age.CHILD, 60);
            TrainingSession session = new TrainingSession(group, coach2, DayOfWeek.TUESDAY, new TimeOfDay(14 + i, 0));
            timetable.addNewTrainingSession(session);
        }

        ArrayList<AbstractMap.SimpleEntry<Coach, Integer>> result = timetable.getCountByCoaches();

        assertEquals(2, result.size()); // Два тренера

        AbstractMap.SimpleEntry<Coach, Integer> first = result.get(0);
        AbstractMap.SimpleEntry<Coach, Integer> second = result.get(1);

        assertEquals(coach1, first.getKey());
        assertEquals(3, first.getValue().intValue());
        assertEquals(coach2, second.getKey());
        assertEquals(2, second.getValue().intValue());
    }
    @Test
    void testGetCountByCoachesSameCount() {
        Timetable timetable = new Timetable();

        Coach coach1 = new Coach("Иванов", "Иван", "Иванович");
        Coach coach2 = new Coach("Петров", "Пётр", "Петрович");


        Group group1 = new Group("Йога", Age.ADULT, 60);
        TrainingSession session1 = new TrainingSession(group1, coach1, DayOfWeek.MONDAY, new TimeOfDay(13, 0));

        Group group2 = new Group("Пилатес", Age.ADULT, 90);
        TrainingSession session2 = new TrainingSession(group2, coach2, DayOfWeek.TUESDAY, new TimeOfDay(14, 0));

        timetable.addNewTrainingSession(session1);
        timetable.addNewTrainingSession(session2);

        ArrayList<AbstractMap.SimpleEntry<Coach, Integer>> result = timetable.getCountByCoaches();

        assertEquals(2, result.size());

        AbstractMap.SimpleEntry<Coach, Integer> first = result.get(0);
        AbstractMap.SimpleEntry<Coach, Integer> second = result.get(1);

        assertTrue(first.getKey().equals(coach1) || first.getKey().equals(coach2));
        assertTrue(second.getKey().equals(coach1) || second.getKey().equals(coach2));
        assertEquals(1, first.getValue().intValue());
        assertEquals(1, second.getValue().intValue());
    }



}
