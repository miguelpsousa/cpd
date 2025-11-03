#include <stdio.h>
#include <iostream>
#include <iomanip>
#include <time.h>
#include <cstdlib>
#include <omp.h>

using namespace std;

#define SYSTEMTIME clock_t

void OnMultParallel1(int n) {
    SYSTEMTIME Time1, Time2;
    double temp;
    int i, j, k;

    double *pha, *phb, *phc;
    pha = (double *)malloc((n * n) * sizeof(double));
    phb = (double *)malloc((n * n) * sizeof(double));
    phc = (double *)malloc((n * n) * sizeof(double));

    // Initialize matrices
    for (i = 0; i < n; i++)
        for (j = 0; j < n; j++)
            pha[i * n + j] = 1.0;

    for (i = 0; i < n; i++)
        for (j = 0; j < n; j++)
            phb[i * n + j] = (double)(i + 1);

    Time1 = clock();

    // Parallel version (Listing 1)
    #pragma omp parallel for private(i, j, k, temp) shared(pha, phb, phc)
    for (i = 0; i < n; i++) {
        for (k = 0; k < n; k++) {
            temp = pha[i * n + k];
            for (j = 0; j < n; j++) {
                phc[i * n + j] += temp * phb[k * n + j];
            }
        }
    }

    Time2 = clock();
    printf("Parallel 1 Time: %3.3f seconds\n", (double)(Time2 - Time1) / CLOCKS_PER_SEC);

    free(pha);
    free(phb);
    free(phc);
}

// Parallel version (Listing 2)
void OnMultParallel2(int n) {
    SYSTEMTIME Time1, Time2;
    double temp;
    int i, j, k;

    double *pha, *phb, *phc;
    pha = (double *)malloc((n * n) * sizeof(double));
    phb = (double *)malloc((n * n) * sizeof(double));
    phc = (double *)malloc((n * n) * sizeof(double));

    // Initialize matrices
    for (i = 0; i < n; i++)
        for (j = 0; j < n; j++)
            pha[i * n + j] = 1.0;

    for (i = 0; i < n; i++)
        for (j = 0; j < n; j++)
            phb[i * n + j] = (double)(i + 1);

    Time1 = clock();

    // Parallel version (Listing 2)
    #pragma omp parallel private(i, k, temp) shared(pha, phb, phc)
    for (i = 0; i < n; i++) {
        for (k = 0; k < n; k++) {
            temp = pha[i * n + k];
            #pragma omp for
            for (j = 0; j < n; j++) {
                phc[i * n + j] += temp * phb[k * n + j];
            }
        }
    }

    Time2 = clock();
    printf("Parallel 2 Time: %3.3f seconds\n", (double)(Time2 - Time1) / CLOCKS_PER_SEC);

    free(pha);
    free(phb);
    free(phc);
}

int main() {
    int n;
    cout << "Enter matrix size: ";
    cin >> n;

    cout << "Running Parallel Version 1...\n";
    OnMultParallel1(n);

    cout << "Running Parallel Version 2...\n";
    OnMultParallel2(n);

    return 0;
}
