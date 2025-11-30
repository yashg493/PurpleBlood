#include <iostream>
#include <vector>
#include <unordered_map>
using namespace std;

long calculateEfficiencyRisk(int process_id_count, int* process_id, int divisor) {
    int n = process_id_count;
    long long count = 0;
    
    vector<long long> f(n + 1);
    f[0] = 0;
    long long prefix = 0;
    for (int i = 1; i <= n; i++) {
        prefix += process_id[i - 1];
        f[i] = prefix - i;
    }
    
    unordered_map<long long, int> freq;
    
    for (int j = 0; j <= n; j++) {
        if (j >= divisor) {
            long long rem = f[j - divisor] % divisor;
            freq[rem]--;
        }
        
        long long rem = f[j] % divisor;
        count += freq[rem];
        freq[rem]++;
    }
    
    return count;
}

int main() {
    // Sample Case 0: n=5, process_id=[1,4,2,3,5], divisor=100
    // Expected: 1
    {
        int process_id[] = {1, 4, 2, 3, 5};
        int n = 5;
        int divisor = 100;
        long result = calculateEfficiencyRisk(n, process_id, divisor);
        cout << "Sample Case 0: " << result << " (Expected: 1)" << endl;
    }
    
    // Sample Case 1: n=3, process_id=[2,2,2], divisor=2
    // Expected: 0
    {
        int process_id[] = {2, 2, 2};
        int n = 3;
        int divisor = 2;
        long result = calculateEfficiencyRisk(n, process_id, divisor);
        cout << "Sample Case 1: " << result << " (Expected: 0)" << endl;
    }
    
    // Example: n=4, process_id=[1,3,2,4], divisor=4
    // Expected: 2
    {
        int process_id[] = {1, 3, 2, 4};
        int n = 4;
        int divisor = 4;
        long result = calculateEfficiencyRisk(n, process_id, divisor);
        cout << "Example:       " << result << " (Expected: 2)" << endl;
    }
    
    return 0;
}
