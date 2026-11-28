Text Editor with Undo/Redo

DSA Project | PS No. 78

Project Overview

The Text Editor with Undo/Redo is a console-based text editing application developed using Java. It allows users to create and manage a document consisting of multiple lines of text.

The main objective of this project is to implement important Data Structures and Algorithms (DSA) concepts in a practical application.

The application provides features such as adding new lines, undoing and redoing operations, searching for words, displaying the document, and counting word occurrences.

Features

- Add new lines to the document.
- Undo the last added line.
- Redo the previously undone operation.
- Display the complete document.
- Search for a specific word in the document.
- Count the occurrences of a word.
- Case-insensitive word searching.
- Automatic clearing of redo history when a new line is added.
- Handle empty documents and invalid operations.

Technologies Used

- Programming Language: Java
- IDE: Visual Studio Code
- Platform: Console Based Application
- Version Control: Git & GitHub

DSA Concepts Used

Data Structure / Algorithm| Application
Linked List| Stores document lines
Stack 1 (Undo)| Stores operations for undo
Stack 2 (Redo)| Restores undone operations
Linear Search| Searches words in document lines
HashMap| Maintains word occurrence counts

How to Run the Project

1. Clone the Repository

git clone YOUR_REPOSITORY_URL

2. Open the Project Folder

cd UndoRedoTextEditor

3. Compile the Java File

javac Main.java

4. Run the Application

java Main

Project Test Cases

1. Normal Input: Add multiple lines and display the document.
2. Boundary Case: Perform undo on an empty document.
3. Invalid Input: Perform redo without any previous undo operation.
4. Different Valid Scenario: Add lines, undo, redo, search for a word, and count occurrences.

Project Structure

UndoRedoTextEditor/
│
├── Main.java
├── README.md
└── Project_Report.pdf

Learning Outcomes

- Understanding Linked List implementation.
- Practical use of Stack operations.
- Understanding Undo and Redo functionality.
- Implementing Linear Search.
- Using HashMap for word frequency counting.
- Improving Java programming and problem-solving skills.

Author

Name: Badal Raj
Branch: B.Tech CSE (AI & ML)
Class: 3F
University: Rungta International Skills University
Project No.: PS 78
Project Title: Text Editor with Undo/Redo

Faculty / Instructor: Mr. Suryamani Verma

---

Thank You!