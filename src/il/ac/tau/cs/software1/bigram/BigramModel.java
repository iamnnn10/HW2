package il.ac.tau.cs.software1.bigram;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Locale;

public class BigramModel {
    public static final int MAX_VOCABULARY_SIZE = 14500;
    public static final String VOC_FILE_SUFFIX = ".voc";
    public static final String COUNTS_FILE_SUFFIX = ".counts";
    public static final String SOME_NUM = "some_num";
    public static final int ELEMENT_NOT_FOUND = -1;

    String[] mVocabulary;
    int[][] mBigramCounts;

    public void initModel(String fileName) throws IOException {
        mVocabulary = buildVocabularyIndex(fileName);
        mBigramCounts = buildCountsArray(fileName, mVocabulary);
    }

    public static String normalizeWord(String token) {
        boolean hasLetter = false;
        boolean allDigits = !token.isEmpty();
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                hasLetter = true;
            }
            if (c < '0' || c > '9') {
                allDigits = false;
            }
        }
        if (hasLetter) {
            return token.toLowerCase(Locale.ROOT);
        }
        if (allDigits) {
            return SOME_NUM;
        }
        return null;
    }

    public static int findIndex(String[] vocabulary, String word) {
        if (word == null) {
            return ELEMENT_NOT_FOUND;
        }
        for (int i = 0; i < vocabulary.length; i++) {
            if (word.equals(vocabulary[i])) {
                return i;
            }
        }
        return ELEMENT_NOT_FOUND;
    }

    private static int findIndexUpTo(String[] vocabulary, String word, int limit) {
        if (word == null) {
            return ELEMENT_NOT_FOUND;
        }
        for (int i = 0; i < limit; i++) {
            if (word.equals(vocabulary[i])) {
                return i;
            }
        }
        return ELEMENT_NOT_FOUND;
    }

    public String[] buildVocabularyIndex(String fileName) throws IOException {
        String[] tempVocab = new String[MAX_VOCABULARY_SIZE];
        int vocabSize = 0;

        BufferedReader reader = new BufferedReader(new FileReader(fileName));
        String line;
        while ((line = reader.readLine()) != null && vocabSize < MAX_VOCABULARY_SIZE) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] tokens = trimmed.split("\\s+");
            for (int i = 0; i < tokens.length && vocabSize < MAX_VOCABULARY_SIZE; i++) {
                String normalized = normalizeWord(tokens[i]);
                if (normalized != null && findIndexUpTo(tempVocab, normalized, vocabSize) == ELEMENT_NOT_FOUND) {
                    tempVocab[vocabSize] = normalized;
                    vocabSize++;
                }
            }
        }
        reader.close();

        String[] result = new String[vocabSize];
        for (int i = 0; i < vocabSize; i++) {
            result[i] = tempVocab[i];
        }
        return result;
    }

    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException {
        int n = vocabulary.length;
        int[][] counts = new int[n][n];

        BufferedReader reader = new BufferedReader(new FileReader(fileName));
        String line;
        while ((line = reader.readLine()) != null) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] tokens = trimmed.split("\\s+");
            int prevIndex = ELEMENT_NOT_FOUND;
            for (int i = 0; i < tokens.length; i++) {
                String normalized = normalizeWord(tokens[i]);
                int currIndex = ELEMENT_NOT_FOUND;
                if (normalized != null) {
                    currIndex = findIndex(vocabulary, normalized);
                }
                if (currIndex == ELEMENT_NOT_FOUND) {
                    prevIndex = ELEMENT_NOT_FOUND;
                } else {
                    if (prevIndex != ELEMENT_NOT_FOUND) {
                        counts[prevIndex][currIndex]++;
                    }
                    prevIndex = currIndex;
                }
            }
        }
        reader.close();

        return counts;
    }

    public void saveModel(String fileName) throws IOException {
        BufferedWriter vocWriter = new BufferedWriter(new FileWriter(fileName + VOC_FILE_SUFFIX));
        vocWriter.write(mVocabulary.length + " words\n");
        for (int i = 0; i < mVocabulary.length; i++) {
            vocWriter.write(i + "," + mVocabulary[i] + "\n");
        }
        vocWriter.close();

        BufferedWriter countsWriter = new BufferedWriter(new FileWriter(fileName + COUNTS_FILE_SUFFIX));
        for (int i = 0; i < mBigramCounts.length; i++) {
            for (int j = 0; j < mBigramCounts[i].length; j++) {
                if (mBigramCounts[i][j] != 0) {
                    countsWriter.write(i + "," + j + ":" + mBigramCounts[i][j] + "\n");
                }
            }
        }
        countsWriter.close();
    }

    public void loadModel(String fileName) throws IOException {
        BufferedReader vocReader = new BufferedReader(new FileReader(fileName + VOC_FILE_SUFFIX));
        String firstLine = vocReader.readLine();
        int vocabSize = 0;
        if (firstLine != null && !firstLine.isEmpty()) {
            String[] headerParts = firstLine.trim().split("\\s+");
            vocabSize = Integer.parseInt(headerParts[0]);
        }

        String[] newVocab = new String[vocabSize];
        String line;
        while ((line = vocReader.readLine()) != null) {
            if (line.isEmpty()) {
                continue;
            }
            int commaIdx = line.indexOf(',');
            int index = Integer.parseInt(line.substring(0, commaIdx));
            String word = line.substring(commaIdx + 1);
            newVocab[index] = word;
        }
        vocReader.close();

        int[][] newCounts = new int[vocabSize][vocabSize];
        BufferedReader countsReader = new BufferedReader(new FileReader(fileName + COUNTS_FILE_SUFFIX));
        while ((line = countsReader.readLine()) != null) {
            if (line.isEmpty()) {
                continue;
            }
            int colonIdx = line.indexOf(':');
            String pairPart = line.substring(0, colonIdx);
            int count = Integer.parseInt(line.substring(colonIdx + 1));

            int commaIdx = pairPart.indexOf(',');
            int i = Integer.parseInt(pairPart.substring(0, commaIdx));
            int j = Integer.parseInt(pairPart.substring(commaIdx + 1));
            newCounts[i][j] = count;
        }
        countsReader.close();

        mVocabulary = newVocab;
        mBigramCounts = newCounts;
    }

    public boolean isLegalSentence(String sentence) {
        if (sentence == null || sentence.isEmpty()) {
            return true;
        }
        String[] words = sentence.split(" ");
        int prevIdx = getWordIndex(words[0]);
        if (prevIdx == ELEMENT_NOT_FOUND) {
            return false;
        }
        for (int i = 1; i < words.length; i++) {
            int currIdx = getWordIndex(words[i]);
            if (currIdx == ELEMENT_NOT_FOUND || mBigramCounts[prevIdx][currIdx] <= 0) {
                return false;
            }
            prevIdx = currIdx;
        }
        return true;
    }

    public int getWordIndex(String word) {
        return findIndex(mVocabulary, word);
    }

    public int getBigramCount(String word1, String word2) {
        int index1 = getWordIndex(word1);
        int index2 = getWordIndex(word2);
        if (index1 == ELEMENT_NOT_FOUND || index2 == ELEMENT_NOT_FOUND) {
            return 0;
        }
        return mBigramCounts[index1][index2];
    }

    public String getMostFrequentProceeding(String word) {
        int[] row = mBigramCounts[getWordIndex(word)];
        int best = ELEMENT_NOT_FOUND;
        for (int i = 0; i < row.length; i++) {
            if (row[i] > 0 && (best == ELEMENT_NOT_FOUND || row[i] > row[best])) {
                best = i;
            }
        }
        return best == ELEMENT_NOT_FOUND ? null : mVocabulary[best];
    }

    public static double calcCosineSim(int[] arr1, int[] arr2) {
        double dot = 0;
        double norm1 = 0;
        double norm2 = 0;
        for (int i = 0; i < arr1.length; i++) {
            dot += (double) arr1[i] * arr2[i];
            norm1 += (double) arr1[i] * arr1[i];
            norm2 += (double) arr2[i] * arr2[i];
        }
        if (norm1 == 0 || norm2 == 0) {
            return -1;
        }
        return dot / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    public String getClosestWord(String word) {
        int wordIndex = getWordIndex(word);
        int best = ELEMENT_NOT_FOUND;
        double bestSim = 0;
        for (int i = 0; i < mVocabulary.length; i++) {
            if (i == wordIndex) {
                continue;
            }
            double sim = calcCosineSim(mBigramCounts[wordIndex], mBigramCounts[i]);
            if (best == ELEMENT_NOT_FOUND || sim > bestSim) {
                best = i;
                bestSim = sim;
            }
        }
        return best == ELEMENT_NOT_FOUND ? word : mVocabulary[best];
    }
}
