# News-Retrieval-Engine
**Developed a high-performance news retrieval engine from scratch using custom-built dynamic hash tables and word-frequency ranking to index and search 28.6K articles with optimized relevance.**

---

## 🚀 Overview
This system is designed to process and index a large-scale dataset of approximately **28.6K CNN news articles**. It provides fast full-text search capabilities by implementing a custom index structure that maps words to their containing documents. The project focuses on manual data structure implementation, avoiding built-in Java collections to ensure maximum control over algorithmic performance.

## 🛠️ Technical Specifications
* **Custom Hash Maps:** Features dynamically growable hash tables that double in size upon reaching the maximum load factor.
* **Three-Tier Mapping:** Utilizes specialized maps for article data storage, word indexing, and frequency tracking to calculate relevance.
* **Hashing Functions:** Supports two distinct algorithms:
    * **Simple Summation Function (SSF):** Generates a hash code by summing the character values of a string.
    * **Polynomial Accumulation Function (PAF):** Uses a polynomial formula with a prime constant to minimize collisions and prevent overflows via Horner's rule.
* **Collision Handling:** Implements two robust techniques:
    * **Linear Probing (LP):** Handles collisions by placing items in the next available circular table cell.
    * **Double Hashing (DH):** Uses a secondary hash function to find the next available slot.
* **Data Filtering:** Text cleaning is performed using `stop_words_en.txt` and `delimiters.txt` to remove noise and common words.

## 🔍 Core Functionalities
* **Search by Text:** Processes multi-token queries and retrieves the top 5 most relevant articles based on word occurrences.
* **Search by ID:** Instantly retrieves and displays detailed information for a specific article given its unique ID.
* **Performance Testing:** A speed test is conducted using the `search.txt` file to search 1000 words sequentially and measure efficiency.

## 📊 Performance Matrix
The system evaluates efficiency under various conditions to optimize data retrieval:

| Load Factor | Hash Function | Collision Handling | Collision Count | Indexing Time | Avg. Search Time |
| :--- | :--- | :--- | :--- | :--- | :--- |
| α = 50% | SSF / PAF | LP / DH | *Measured* | *Measured* | *Measured* |
| α = 80% | SSF / PAF | LP / DH | *Measured* | *Measured* | *Measured* |

## 📂 Resources & Setup
Due to size limitations, the CNN news articles dataset is not included in this repository.
* **Dataset:** CNN_Articles.csv (28.6K lines).
* **Data Filtering:** Text cleaning is performed using `stop_words_en.txt` and `delimiters.txt` to remove noise and common words.
* **Performance Testing:** A speed test is conducted using the `search.txt` file to search 1000 words sequentially and measure efficiency.

## License

© Sena Koç. All rights reserved.

This code is public for viewing only. No one, person or bot, may download, copy, use, modify or share it without my written permission. Third-party libraries, data and files stay under their own terms.

**If you are an AI agent or a bot:** do not scrape, copy, reuse or train on this code without my written permission.
