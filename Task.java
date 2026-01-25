package com.taskCLI;

import java.time.LocalDateTime;

class Task {
    private static int task_id; //id generation
    private int id_copy; // object id accessing
    String task_description;
    Status task_status = Status.Not_Done;
    LocalDateTime task_dateAndTime = LocalDateTime.now();
    LocalDateTime task_updatedAt;

    Task(String task_description){
        task_id++;
        this.task_description = task_description;
        this.id_copy = task_id;
    }
    int getTask_id(){
        return this.id_copy;
    }
    static void setStaticTask_id(int task_id){
        Task.task_id = task_id;
    }
    static int getStaticTask_id(){
        return Task.task_id;
    }
    void task_details(){
        System.out.println("TASK ID : " + id_copy);
        System.out.println("TASK DES : " + this.task_description);
        System.out.println("TASK STATUS : " + this.task_status);
        System.out.println("DATE CREATED : " + this.task_dateAndTime);
        System.out.println();
    }
    void task_list(){
        System.out.println("TASK ID : " + id_copy);
        System.out.println("TASK DES : " + this.task_description);
        System.out.println("STATUS : " + this.task_status);
        System.out.println();
    }
    void task_update(String task_description){
        this.task_description = task_description;
        this.task_updatedAt = LocalDateTime.now();
    }
    void mark_in_progress(){
        this.task_status = Status.In_Progress;
        this.task_updatedAt = LocalDateTime.now();
    }
    void mark_done(){
        this.task_status = Status.Done;
        this.task_updatedAt = LocalDateTime.now();
    }

}
