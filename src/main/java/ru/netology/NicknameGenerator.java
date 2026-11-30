package ru.netology;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerArray;

public class NicknameGenerator {
    private static final int TEXTS_COUNT = 100_000;

    private static final String[] texts = new String[TEXTS_COUNT];

    private static final AtomicIntegerArray counted = new AtomicIntegerArray(TEXTS_COUNT);

    private static final AtomicInteger count3 = new AtomicInteger();
    private static final AtomicInteger count4 = new AtomicInteger();
    private static final AtomicInteger count5 = new AtomicInteger();

    public static void main(String[] args) throws InterruptedException {
        Random random = new Random();

        for (int i = 0; i < texts.length; i++) {
            texts[i] = generateText("abc", 3 + random.nextInt(3));
        }

        Thread palindromeThread = new Thread(() -> checkAll(0));
        Thread sameLettersThread = new Thread(() -> checkAll(1));
        Thread increasingThread = new Thread(() -> checkAll(2));

        palindromeThread.start();
        sameLettersThread.start();
        increasingThread.start();

        palindromeThread.join();
        sameLettersThread.join();
        increasingThread.join();

        System.out.println("Красивых слов с длиной 3: " + count3.get() + " шт");
        System.out.println("Красивых слов с длиной 4: " + count4.get() + " шт");
        System.out.println("Красивых слов с длиной 5: " + count5.get() + " шт");
    }

    public static String generateText(String letters, int length) {
        Random random = new Random();
        StringBuilder text = new StringBuilder();

        for (int i = 0; i < length; i++) {
            text.append(letters.charAt(random.nextInt(letters.length())));
        }

        return text.toString();
    }

    private static void checkAll(int criterion) {
        for (int i = 0; i < texts.length; i++) {
            String word = texts[i];

            boolean beautiful = switch (criterion) {
                case 0 -> isPalindrome(word);
                case 1 -> isSameLetter(word);
                case 2 -> isIncreasing(word);
                default -> throw new IllegalArgumentException("Неизвестный критерий: " + criterion);
            };

            if (beautiful && counted.compareAndSet(i, 0, 1)) {
                incrementCounter(word.length());
            }
        }
    }

    private static boolean isPalindrome(String word) {
        int left = 0;
        int right = word.length() - 1;

        while (left < right) {
            if (word.charAt(left) != word.charAt(right)) {
                return false;
            }
            left++;
            right--;
        }

        return true;
    }

    private static boolean isSameLetter(String word) {
        char first = word.charAt(0);

        for (int i = 1; i < word.length(); i++) {
            if (word.charAt(i) != first) {
                return false;
            }
        }

        return true;
    }

    private static boolean isIncreasing(String word) {
        for (int i = 1; i < word.length(); i++) {
            if (word.charAt(i) < word.charAt(i - 1)) {
                return false;
            }
        }

        return true;
    }

    private static void incrementCounter(int length) {
        switch (length) {
            case 3 -> count3.incrementAndGet();
            case 4 -> count4.incrementAndGet();
            case 5 -> count5.incrementAndGet();
            default -> throw new IllegalArgumentException("Неожиданная длина: " + length);
        }
    }
}