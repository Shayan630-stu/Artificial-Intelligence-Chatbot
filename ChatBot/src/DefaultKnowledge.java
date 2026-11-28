/**
 * DefaultKnowledge - sample training data (a fictional university) that is written to
 * data/faq.txt the first time the program runs. Edit that file to train the bot on your own FAQs.
 */
public final class DefaultKnowledge {
    private DefaultKnowledge() { }

    public static final String TEXT = """
# Horizon University - sample FAQ knowledge base (all details are fictional)
# Format:  [Category]  then  Q: question lines (variants)  and  A: answer

[Admissions]

Q: How do I apply for admission?
Q: What is the admission process?
Q: How can I register as a new student?
Q: Where can I fill the application form?
A: Apply online through the Admission Portal: create an account, fill in the application form, upload your documents and pay the application fee. You will get a confirmation email within 2 working days.

Q: What are the admission requirements?
Q: Which documents are required for admission?
Q: What is the eligibility criteria for undergraduate programs?
A: For undergraduate programs you need at least 60% marks in Intermediate (or equivalent), a copy of your ID card, passport-size photographs, academic transcripts and a valid entry test score.

Q: What is the last date to apply?
Q: When is the admission deadline?
Q: When do admissions close?
A: Fall intake applications close on 31 August and Spring intake applications close on 31 January. Late applications may be accepted for two weeks after the deadline with a late fee.

Q: Is there an entry test?
Q: Do I have to give an admission test?
Q: When is the entry test held?
A: Yes. The Horizon Entry Test (HET) is held every month on campus and online. Register for it on the Admission Portal. Results are announced within 5 days.

Q: Can international students apply?
Q: Do you accept foreign students?
Q: How can overseas students get admission?
A: Yes, international students are welcome. Submit your transcripts, passport copy and English proficiency proof. After admission the International Office will issue your visa support letter.

Q: Can I transfer from another university?
Q: Is credit transfer possible?
A: Yes. Transfer students can apply any time before the semester starts. Courses with grade B or higher from a recognised university can be transferred, up to 50% of the program credits.

[Academics]

Q: Which programs do you offer?
Q: What courses are available?
Q: Which degrees can I study at your university?
A: Undergraduate: Computer Science, Software Engineering, Data Science, Electrical Engineering, Business Administration, Accounting and Finance, Psychology, and Media Studies. Postgraduate: MS Computer Science, MBA and MS Data Science.

Q: How long is a bachelor degree?
Q: What is the duration of the BS program?
A: A bachelor degree takes 4 years (8 semesters). A master degree takes 2 years (4 semesters).

Q: When does the semester start?
Q: What is the academic calendar?
Q: What are the semester dates?
A: The Fall semester starts in the first week of September and the Spring semester starts in the first week of February. The full academic calendar is on the student portal.

Q: What is the attendance policy?
Q: How much attendance is required?
A: Students must attend at least 75% of the classes in every course. Students below this limit may not be allowed to sit in the final exam.

Q: How does grading work?
Q: What is the GPA system?
Q: What is the grading scale?
A: Horizon uses a 4.0 grading scale: A = 4.0, B = 3.0, C = 2.0, D = 1.0 and F = 0. A minimum CGPA of 2.0 is required to graduate.

Q: When are the exams held?
Q: What is the exam schedule?
Q: When are the midterm and final exams?
A: Midterm exams are held in week 8 and final exams in weeks 16 and 17 of each semester. The date sheet is published at least two weeks before the exams.

Q: How can I check my result?
Q: Where can I see my grades?
A: Log in to the Student Portal and open Academics, then Results. Results are normally uploaded within 10 days after the final exams.

Q: Can I change my program?
Q: How do I switch my major?
A: Yes. After completing your first semester with a CGPA of at least 2.5 you can submit a Program Change Request to the Registrar Office. Approval depends on seat availability.

Q: Do you offer online classes?
Q: Is distance learning available?
A: Most programs are on campus. Selected courses and the MBA are offered in a hybrid mode with recorded lectures and live online sessions.

Q: How can I get an internship?
Q: Do you provide internship opportunities?
A: The Career Services Office arranges internships with more than 150 partner companies. A 8-week internship is part of the 6th semester. You can apply through the Career Portal.

Q: Do you help with jobs after graduation?
Q: What are the placement statistics?
A: Yes. About 85% of our graduates receive a job offer or start higher studies within 6 months. Career Services holds job fairs twice a year and offers CV and interview workshops.

[Fees and Scholarships]

Q: What is the tuition fee?
Q: How much does the program cost?
Q: What is the fee structure?
Q: How much is the fee per semester?
A: Per semester fee: Rs. 95,000 for Computer Science and Engineering programs and Rs. 80,000 for Business and Social Sciences programs. There is also a one-time admission fee of Rs. 20,000.

Q: Can I pay the fee in installments?
Q: Is there a payment plan?
A: Yes. The semester fee can be paid in two equal installments: the first before the semester starts and the second before the midterm exams.

Q: How can I pay my fee?
Q: What are the fee payment methods?
Q: Can I pay my fee by card or bank transfer?
A: You can pay by online banking or card on the Student Portal, or at any partner bank branch using the fee challan printed from the portal.

Q: What scholarships are available?
Q: Do you offer financial aid?
Q: How can I get a scholarship?
A: Merit scholarships from 25% to 100% are given for 85% or more marks in the entry test. Need-based financial aid is also available. Apply with the Financial Aid Form and income documents when you submit your application.

Q: What is the refund policy?
Q: Can I get my fee back if I withdraw?
A: 100% of the tuition fee is refunded if you withdraw before the semester starts, 50% within the first two weeks, and nothing after that. The admission fee is not refundable.

Q: What happens if I pay the fee late?
Q: Is there a late fee penalty?
A: A late fee of Rs. 500 per day is charged up to a maximum of Rs. 10,000. Students with unpaid fees may be blocked from exams and the portal.

[Campus Life]

Q: Is hostel accommodation available?
Q: How do I apply for a hostel?
Q: How much is the hostel fee?
A: Yes. There are separate hostels for male and female students. The hostel charge is Rs. 18,000 per month including meals. Apply through the Student Portal after you receive your admission letter.

Q: What are the library timings?
Q: When does the library open?
A: The library is open Monday to Friday from 8:00 AM to 10:00 PM and Saturday from 9:00 AM to 5:00 PM. It is closed on Sunday. A 24-hour study hall is open during exam weeks.

Q: Is there a university bus service?
Q: Do you provide transport facility?
Q: Which areas do the buses cover?
A: Yes. University buses run on 12 routes covering the major areas of the city. The transport fee is Rs. 6,000 per month. Routes and timings are available at the Transport Office.

Q: What sports facilities are available?
Q: Is there a gym on campus?
A: The campus has a gymnasium, a cricket ground, football and basketball courts, a swimming pool and indoor games rooms. Gym membership is free for students.

Q: Which societies and clubs can I join?
Q: What extracurricular activities do you offer?
A: There are more than 25 societies, including the Coding Club, Debating Society, Robotics Club, Drama Society, Photography Club, Entrepreneurship Cell and Volunteer Corps. Registration opens in the first month of each semester.

Q: Is there a cafeteria on campus?
Q: What food options are available?
A: Yes. There are two cafeterias and a food court with affordable meals, snacks and beverages. The cafeterias are open from 8:00 AM to 8:00 PM.

Q: Is WiFi available on campus?
Q: How do I connect to the internet?
A: High-speed WiFi covers the whole campus. Connect to the network named Horizon-Student using your Student ID and portal password.

[Student Services]

Q: How do I get my student ID card?
Q: What should I do if I lose my ID card?
A: The ID card is issued in the first week after fee payment from the Student Affairs Office. For a lost card, submit an application with a Rs. 500 replacement fee.

Q: How can I get my transcript or degree certificate?
Q: How do I request official documents?
A: Submit a request on the Student Portal under Documents. A transcript is ready in 3 working days and the degree certificate in 2 weeks after the convocation.

Q: Is there a medical facility on campus?
Q: Is there a clinic or doctor available?
A: Yes. The campus health centre has a doctor and nurses available Monday to Saturday from 9:00 AM to 5:00 PM. Emergency ambulance service is available around the clock.

Q: Do you provide counselling support?
Q: Is mental health support available for students?
A: Yes. The Student Counselling Centre offers free and confidential sessions with trained counsellors. Book an appointment through the portal or visit Room 105 in the Student Affairs building.

Q: What are the university office hours?
Q: When is the administration office open?
A: Administration offices are open Monday to Friday from 9:00 AM to 5:00 PM. The Admissions Office is also open on Saturday from 9:00 AM to 1:00 PM.

[Contact]

Q: How can I contact the university?
Q: What is the phone number and email address?
Q: How can I reach the admissions office?
A: Phone: +92-00-0000000. General email: info@horizon.example. Admissions email: admissions@horizon.example. (Sample details - replace them with real ones in data/faq.txt.)

Q: Where is the university located?
Q: What is the campus address?
Q: How do I get to the campus?
A: Horizon University, University Road, Main Campus (sample address). The campus is 10 minutes from the city centre and has a free parking area.

Q: Can I visit the campus?
Q: Do you arrange campus tours?
A: Yes. Campus tours run every Saturday at 11:00 AM. Book your place through the Admissions Office. An Open Day is held every March.
""";
}
