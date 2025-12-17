# Rokbot

**Project Overview:**
Rokbot is an automated tool for the game *Rise of Kingdoms* that helps users quickly answer timed quiz questions. It captures screenshots of the in-game quiz, detects text, and performs searches using multiple engines to provide possible answers in real-time.

## Tech Stack / Libraries

- **Language:** Java 17
- **Build Tool:** Maven
- **Search Engines:** Bing, Gemini API
- **Other:** Uses vision API for image text detection and processing

## Features

- **Screenshot Capture:** Press F1 to capture the in-game quiz question.
- **Text Detection:** Automatically detects text from the screenshot.
- **Multi-Engine Search:** Queries Bing and Gemini API for possible answers.
- **Re-Search:** Press F5 to rerun Bing search in case of inaccuracies.
- **Shutdown:** Press F9 to safely exit the program.
- **Timed Quiz Assistance:** Designed to provide answers quickly during the in-game quiz.
- **Extensible:** Modular codebase designed for adding additional search engines or logic.

## Screenshots

### Source of Questions
![Source of Questions](assets/ExampleQuestionSource.png)

### Program Display
![Program Display](assets/ExampleOutput.png)

## Requirements

- Java 17 or higher
- Internet connection (required for search engine queries)
- You must set the following environment variables:
  - `GEMINI_API_KEY` for Gemini searches
  - `VISION_API_KEY` for vision-related functionality

Example (Linux/macOS):
```bash
export GEMINI_API_KEY=your_key_here
export VISION_API_KEY=your_key_here
```

Example (Windows PowerShell):
```powershell
setx GEMINI_API_KEY "your_key_here"
setx VISION_API_KEY "your_key_here"
```

## Installation

1. **Clone the Repository**

```bash
git clone https://github.com/YourUsername/rokbot.git
cd rokbot
```

2. **Build the Project with Maven**

```bash
mvn clean install
```

3. **Run the Application**

```bash
mvn exec:java -Dexec.mainClass="com.sndonecker.rokbot.app.AppController"
```

## Usage

- **F1:** Capture the current quiz screenshot, detect text, and perform Bing and Gemini searches.
- **F5:** Rerun Bing search to improve accuracy.
- **F9:** Shut down the program safely.

## Contributing

1. Fork the repository.
2. Create a new branch for your feature or bug fix.
3. Submit a pull request with a clear description of changes.

## License

MIT License. See [LICENSE](LICENSE) for details.

## Contact

For questions or support, reach out to **Stephen Donecker** at `your-email@example.com`.

