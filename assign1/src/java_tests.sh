#!/bin/bash

# Create results folder with timestamp
TIMESTAMP=$(date +"%Y%m%d-%H%M%S")
RESULTS_DIR="java_results_${TIMESTAMP}"
mkdir -p "${RESULTS_DIR}"

# Matrix sizes for testing
SIZES=(600 1000 1400 1800 2200 2600 3000)

# Output CSVs
echo "MatrixSize,ExecutionTime,L1_DCM,L2_DCM" > "${RESULTS_DIR}/java_standard_multiplication.csv"
echo "MatrixSize,ExecutionTime,L1_DCM,L2_DCM" > "${RESULTS_DIR}/java_line_multiplication.csv"

# Compile the Java file
echo "Compiling Java file..."
javac MatrixProduct.java
if [ $? -ne 0 ]; then
    echo "Error compiling Java file. Exiting."
    exit 1
fi

# Set class name manually
CLASSNAME="MatrixProduct"
echo "Using class name: $CLASSNAME"

# Run tests
echo "Running Java tests..."
for size in "${SIZES[@]}"; do
    echo "Standard Java Multiplication - ${size}x${size}"
    output=$(java "$CLASSNAME" 1 "$size" 2>&1)
    
    # Print entire output for debugging
    echo "Full output:"
    echo "$output"
    
    # Extract time using the specific marker we added
    time=$(echo "$output" | grep "EXECUTION_TIME:" | awk '{print $2}')
    if [ -z "$time" ]; then
        echo "WARNING: Could not extract execution time for standard multiplication, size $size"
        time="0.0"
    fi
    
    echo "${size},${time},0,0" >> "${RESULTS_DIR}/java_standard_multiplication.csv"
    echo "Recorded time: $time seconds"

    echo "Line-by-Line Java Multiplication - ${size}x${size}"
    output=$(java "$CLASSNAME" 2 "$size" 2>&1)
    
    # Print entire output for debugging
    echo "Full output:"
    echo "$output"
    
    # Extract time using the specific marker we added
    time=$(echo "$output" | grep "EXECUTION_TIME:" | awk '{print $2}')
    if [ -z "$time" ]; then
        echo "WARNING: Could not extract execution time for line multiplication, size $size"
        time="0.0"
    fi
    
    echo "${size},${time},0,0" >> "${RESULTS_DIR}/java_line_multiplication.csv"
    echo "Recorded time: $time seconds"
done

echo "✅ Java tests completed! Results saved in: ${RESULTS_DIR}"
cat "${RESULTS_DIR}/java_standard_multiplication.csv"
cat "${RESULTS_DIR}/java_line_multiplication.csv"