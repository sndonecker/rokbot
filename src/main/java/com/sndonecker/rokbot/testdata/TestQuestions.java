package com.sndonecker.rokbot.testdata;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class TestQuestions {

    // The main list to hold all the individual tests. Declared static and private.
    private static final List<LinkedList<String>> ALL_TESTS;
    
    // A static counter to keep track of the index of the next test to be returned.
    private static int currentTestIndex = 0;

    // Static block to initialize the list of tests once.
    static {
        ALL_TESTS = new ArrayList<>();

        // Test 1
        LinkedList<String> test1 = new LinkedList<>();
        test1.add("Which of the following technologies precedes 'Horsemanship'?");
        test1.add("Scale Armor");
        test1.add("Military Discipline");
        test1.add("Pathfinding");
        test1.add("Tracking");
        ALL_TESTS.add(test1);

        // Test 2
        LinkedList<String> test2 = new LinkedList<>();
        test2.add("In which year did Richard the Lionheart and Saladin sign a truce?");
        test2.add("1192");
        test2.add("1286");
        test2.add("1360");
        test2.add("1083");
        ALL_TESTS.add(test2);

        // Test 3
        LinkedList<String> test3 = new LinkedList<>();
        test3.add("On average, which of the following animals is the largest?");
        test3.add("Monkey");
        test3.add("Blue Whale");
        test3.add("Hamster");
        test3.add("Crab");
        ALL_TESTS.add(test3);

        // Test 4
        LinkedList<String> test4 = new LinkedList<>();
        test4.add("In RoK, which of the following armaments can be used with the arch formation?");
        test4.add("Emblem of the North");
        test4.add("A Record of Vengeance");
        test4.add("Eye of Horus");
        test4.add("Fleur de Lys Banner");
        ALL_TESTS.add(test4);

        // Test 5
        LinkedList<String> test5 = new LinkedList<>();
        test5.add("What date is World Environment Day held each year?");
        test5.add("June 5th");
        test5.add("May 7th");
        test5.add("July 5th");
        test5.add("May 5th");
        ALL_TESTS.add(test5);

        // Test 6
        LinkedList<String> test6 = new LinkedList<>();
        test6.add("Which commander is known as 'The Immortal Hammer'?");
        test6.add("Yi Seong-Gye");
        test6.add("Hannibal Barca");
        test6.add("Charles Martel");
        test6.add("El Cid");
        ALL_TESTS.add(test6);

        // Test 7
        LinkedList<String> test7 = new LinkedList<>();
        test7.add("What is Julius Caesar's nickname in Rise of Kingdoms?");
        test7.add("Shield of the People");
        test7.add("Imperial Pioneer");
        test7.add("Holy Overlord");
        test7.add("The Uncrowned Emperor");
        ALL_TESTS.add(test7);

        // Test 8
        LinkedList<String> test8 = new LinkedList<>();
        test8.add("How often is the FIFA World Cup held?");
        test8.add("Every 5 years");
        test8.add("Every 2 years");
        test8.add("Every 3 years");
        test8.add("Every 4 years");
        ALL_TESTS.add(test8);
    }

    /**
     * Returns the next test in the sequence. Once all tests have been returned,
     * it loops back to the first test.
     * * @return A LinkedList<String> representing a single test (question + options).
     * Returns null if the list of tests is empty.
     */
    public static LinkedList<String> getNextTest() {
        if (ALL_TESTS.isEmpty()) {
            return null; // Handle the case where there are no tests
        }

        // Get the test at the current index
        LinkedList<String> nextTest = ALL_TESTS.get(currentTestIndex);

        // Increment the index for the next call
        currentTestIndex++;

        // If the index goes past the last element, reset it to 0 to loop
        if (currentTestIndex >= ALL_TESTS.size()) {
            currentTestIndex = 0;
        }

        return nextTest;
    }

    /**
     * Optional: Returns the total number of tests available.
     * @return The size of the test list.
     */
    public static int getTotalTests() {
        return ALL_TESTS.size();
    }
}