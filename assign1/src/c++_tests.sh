#!/bin/bash

# Timestamped results folder
TIMESTAMP=$(date +"%Y%m%d-%H%M%S")
RESULTS_DIR="c++_results_${TIMESTAMP}"
mkdir -p "${RESULTS_DIR}"

# ==========
# Settings
# ==========

SMALL_SIZES=(600 1000 1400 1800 2200 2600 3000)
LARGE_SIZES=(4096 6144 8192 10240)
BLOCK_SIZES=(128 256 512)
THREADS=(1 2 4 8 16)

# ==========
# C++ Single-Core Tests
# ==========

echo "MatrixSize,ExecutionTime,L1_DCM,L2_DCM" > "${RESULTS_DIR}/standard_multiplication.csv"
echo "MatrixSize,ExecutionTime,L1_DCM,L2_DCM" > "${RESULTS_DIR}/line_multiplication.csv"
echo "MatrixSize,BlockSize,ExecutionTime,L1_DCM,L2_DCM" > "${RESULTS_DIR}/block_multiplication.csv"

echo "Compiling C++ PAPI program..."
g++ -O2 MatrixProduct.cpp -o matrix_product -lpapi

for size in "${SMALL_SIZES[@]}"; do
    echo -e "1\n${size}\n0" > input.txt
    output=$(./matrix_product < input.txt)
    time=$(echo "$output" | grep "Time:" | head -n 1 | grep -oP '[0-9]+\.[0-9]+')
    l1=$(echo "$output" | grep "L1 DCM:" | grep -oP 'L1 DCM:\s*\K[0-9]+')
    l2=$(echo "$output" | grep "L2 DCM:" | grep -oP 'L2 DCM:\s*\K[0-9]+')
    echo "${size},${time:-0.0},${l1:-0},${l2:-0}" >> "${RESULTS_DIR}/standard_multiplication.csv"
done

for size in "${SMALL_SIZES[@]}" "${LARGE_SIZES[@]}"; do
    echo -e "2\n${size}\n0" > input.txt
    output=$(./matrix_product < input.txt)
    time=$(echo "$output" | grep "Time:" | head -n 1 | grep -oP '[0-9]+\.[0-9]+')
    l1=$(echo "$output" | grep "L1 DCM:" | grep -oP 'L1 DCM:\s*\K[0-9]+')
    l2=$(echo "$output" | grep "L2 DCM:" | grep -oP 'L2 DCM:\s*\K[0-9]+')
    echo "${size},${time:-0.0},${l1:-0},${l2:-0}" >> "${RESULTS_DIR}/line_multiplication.csv"
done

for size in "${LARGE_SIZES[@]}"; do
    for block in "${BLOCK_SIZES[@]}"; do
        echo -e "3\n${size}\n${block}\n0" > input.txt
        output=$(./matrix_product < input.txt)
        time=$(echo "$output" | grep "Time:" | head -n 1 | grep -oP '[0-9]+\.[0-9]+')
        l1=$(echo "$output" | grep "L1 DCM:" | grep -oP 'L1 DCM:\s*\K[0-9]+')
        l2=$(echo "$output" | grep "L2 DCM:" | grep -oP 'L2 DCM:\s*\K[0-9]+')
        echo "${size},${block},${time:-0.0},${l1:-0},${l2:-0}" >> "${RESULTS_DIR}/block_multiplication.csv"
    done
done

# ==========
# Parallel Multi-Core Tests
# ==========

echo "Algorithm,MatrixSize,NumThreads,ExecutionTime" > "${RESULTS_DIR}/parallel_multiplication.csv"

echo "Compiling OpenMP parallel C++..."
g++ -O2 -fopenmp Parallel.cpp -o parallel_matrix_product

for size in 1000 2000 4096; do
    for threads in "${THREADS[@]}"; do
        export OMP_NUM_THREADS=$threads
        echo "${size}" > input_parallel.txt
        output=$(./parallel_matrix_product < input_parallel.txt)
        time1=$(echo "$output" | grep "Parallel 1 Time:" | grep -oP '[0-9]+\.[0-9]+')
        time2=$(echo "$output" | grep "Parallel 2 Time:" | grep -oP '[0-9]+\.[0-9]+')
        echo "Parallel1,${size},${threads},${time1:-0.0}" >> "${RESULTS_DIR}/parallel_multiplication.csv"
        echo "Parallel2,${size},${threads},${time2:-0.0}" >> "${RESULTS_DIR}/parallel_multiplication.csv"
    done
done

# ==========
# Cleanup
# ==========

rm -f input.txt input_parallel.txt
echo "All tests completed successfully. Results stored in: ${RESULTS_DIR}"
