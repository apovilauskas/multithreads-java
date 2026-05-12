# CSV Multithreading Project

This Java program loads data from 3 CSV files using separate threads:

- `MOCK_DATA1.csv`
- `MOCK_DATA2.csv`
- `MOCK_DATA3.csv`

## Features

- 3 threads run at the same time, one thread per file.
- Each thread shows progress every 100 loaded lines.
- Thread completion messages are displayed after loading is finished.
- Loaded data is shown in a table with these fields:

`id, first_name, last_name, email, gender, country, domain_name, birth_date`

## Data Processing

Using Java Stream API, the program supports:

- Filtering records by birth date range (`from` - `to`)
- Sorting text fields alphabetically (A-Z / Z-A)
- Sorting numeric fields (ascending / descending)

## Additional Features

- Thread-safe data handling
- Exception handling for file reading and thread execution
- Real-time execution monitoring in console
```
