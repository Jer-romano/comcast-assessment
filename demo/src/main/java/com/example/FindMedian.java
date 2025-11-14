package com.example;
/**
 * Finds the median of an array of numbers by first sorting the array using mergeSort,
 * then finding the middle element by index.
 * @author jeremyromano
 */
public class FindMedian {

    public static void main(String[] args) {
        int[] testNumbers = {4, 7, 2, 9, 8, 11, 20, 1, 15, 5};

        int median = sortAndFindMedian(testNumbers);

        System.out.println("Sorted numbers:");
        for (int n : testNumbers) {
            System.out.print(n + " ");
        }

        System.out.println("\nMedian: " + median);
    }

    //function first calls mergeSort, then finds the median
    public static int sortAndFindMedian(int[] numbers) {
        mergeSort(numbers, 0, numbers.length - 1);

        int n = numbers.length;
        if (n % 2 == 0) { //if length of array is even
            return (numbers[n / 2 - 1] + numbers[n / 2]) / 2;
        } else { //length of array is odd
            return numbers[n / 2];
        }
    }

    // sorts the array of numbers recursively
    public static void mergeSort(int[] arr, int left, int right) {
        if (left < right) {
            int mid = (left + right) / 2;

            mergeSort(arr, left, mid);
            mergeSort(arr, mid + 1, right);

            merge(arr, left, mid, right);
        }
    }

    //helper function to mergeSort
    private static void merge(int[] arr, int left, int mid, int right) {
        int size1 = mid - left + 1;
        int size2 = right - mid;

        int[] L = new int[size1];
        int[] R = new int[size2];

        for (int i = 0; i < size1; i++)
            L[i] = arr[left + i];
        for (int i = 0; i < size2; i++)
            R[i] = arr[mid + 1 + i];

        int i = 0, j = 0, k = left;

        while (i < size1 && j < size2) {
            if (L[i] <= R[j]) {
                arr[k] = L[i];
                i++;
            } else {
                arr[k] = R[j];
                j++;
            }
            k++;
        }

        while (i < size1) {
            arr[k] = L[i];
            i++;
            k++;
        }

        while (j < size2) {
            arr[k] = R[j];
            j++;
            k++;
        }
    }
}
