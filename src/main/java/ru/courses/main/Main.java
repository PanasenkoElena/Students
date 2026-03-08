package ru.courses.main;

import ru.courses.main.Student;


public class Main {
    public static void main(String[] args)  {
        {
            Student stud = new Student("FIO1");
            stud.addGrade(3);
            stud.addGrade(4);
            System.out.println(stud);
            Student stud2 = new Student(null);
        }

    }


}