# Horizon Assistant - AI Chatbot (Java Swing GUI)

A desktop chatbot that answers frequently asked questions in real time. It combines
**rule-based answers**, **Natural Language Processing** and a **machine learning model (TF-IDF + cosine similarity)**,
and it can **learn new answers** from the user.

The sample knowledge is a fictional university (admissions, fees, hostel, exams ...).
Replace `data/faq.txt` with your own FAQs to use it for any topic.

## Features
- Modern chat window: message bubbles, typing animation, timestamps, suggestion chips
- **Rule engine**: greetings, small talk, time, date, maths (`12 * (3 + 4)`), remembers your name, jokes
- **NLP pipeline**: normalisation > tokenisation > spell correction (edit distance) > synonym mapping > stop-word removal > stemming
- **Machine learning**: TF-IDF vectors for every training question, cosine similarity to find the best answer
- **Confidence handling**: confident answer, "not sure" answer with suggestions, or fallback for off-topic questions
- **Learns**: add new question/answer pairs in the *Knowledge Base* tab; the model retrains instantly and the data is saved to `data/faq.txt`
- **Feedback**: "Helpful / Not helpful" buttons (logged to `data/feedback.log`); "Not helpful" opens the teach form with your question filled in
- **Insights tab**: usage statistics, chart, and a live view of how the last message was processed (great for demonstrations)
- Browse all topics in a tree, search / delete training data, export the chat to a text file

## Project Structure
```
ChatBot/
+-- src/
|   +-- Main.java            entry point
|   +-- MainFrame.java       main window
|   +-- ChatPanel.java       scrolling conversation view
|   +-- MessageRow.java      one chat bubble (custom painted)
|   +-- TypingRow.java       "typing..." animation
|   +-- TopicsPanel.java     topics tree
|   +-- KnowledgePanel.java  view / teach / delete training data
|   +-- InsightsPanel.java   statistics and NLP debug view
|   +-- ChatBot.java         decision logic (rules + ML + thresholds)
|   +-- RuleEngine.java      pattern-based answers, maths parser
|   +-- TextProcessor.java   NLP pipeline (spelling, synonyms, stemming)
|   +-- TfIdfModel.java      the machine learning model
|   +-- KnowledgeBase.java   reads / writes data/faq.txt
|   +-- FaqEntry.java, BotReply.java, DefaultKnowledge.java
|   +-- Evaluation.java      measures accuracy on unseen questions
|   +-- Theme, FlatButton, Chip, StatCard, PieChart  (UI helpers)
+-- data/faq.txt             training data (edit me!)
+-- run.bat / run.sh         compile and run
+-- evaluate.bat             run the accuracy test
```

## Requirements
JDK 17 or newer (JDK 21 recommended). Check with `javac --version`.
Windows install: `winget install -e --id Microsoft.OpenJDK.21` (then reopen the terminal).

## How to Run
**Windows:** double-click `run.bat`, or in a terminal inside this folder:
```
javac -encoding UTF-8 -d out src\*.java
java -cp out Main
```
**VS Code:** install "Extension Pack for Java", open this folder, open `src/Main.java` and click **Run**.
Run from the project folder so `data/faq.txt` is found.

Accuracy test: `evaluate.bat` (or `java -cp out Evaluation`).

## Training data format (data/faq.txt)
```
[Category]

Q: How do I apply for admission?
Q: What is the admission process?
A: Apply online through the portal ...
```
Several `Q:` lines = different ways of asking the same question (more variants = better accuracy).
Use **File > Reload Knowledge Base** after editing the file by hand.

## How the Machine Learning Works
1. **Training:** every training question is cleaned by the NLP pipeline and converted to a TF-IDF vector
   (rare words get more weight than common words).
2. **Prediction:** the user's message is cleaned and converted to a vector in the same way.
3. **Matching:** cosine similarity between the message and every training question. The FAQ entry with the
   highest score is the answer.
4. **Coverage penalty:** if many of the user's words are unknown, the score is reduced so off-topic questions
   are not answered confidently.
5. **Decision:** score >= 0.40 answer, 0.20 to 0.40 "not sure" answer + suggestions, below 0.20 fallback.

Measured on 38 unseen paraphrased questions: about 95% top-1 accuracy, and off-topic questions were
not answered confidently (see `Evaluation.java`).

## Try These
- `how much do i have to pay per semester`   (paraphrase)
- `admision deadlin`   (spelling mistakes)
- `when does the library open`
- `12 * (3 + 4)`, `what time is it`, `my name is Sara`
- `what is the capital of France`   (off-topic -> fallback)
- Teach it: Knowledge Base tab > question `What is the dress code?` > answer > Add and Retrain, then ask it.
