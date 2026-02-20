package com.taskCLI;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {

        ArrayList<Task> taskList = readTasks();

        if (args.length == 0){
            System.out.println(
                            "No command provided.\n" +
                            "Use 'task-cli help' to see available commands."
                );
        } else {
            // add
            if (args[0].equals("add")) {
                taskList.add(new Task(args[1]));
                System.out.println("task added ID : " + taskList.getLast().getTask_id());
                writeTasks(taskList);
            }
            // list
            else if (args[0].equals("list")) {
                for (Task task : taskList) {
                    task.task_list();
                }
            }
            // delete
            else if (args[0].equals("delete")) {
                int i = indexID(args[1], taskList);
                if (i != -1) {
                    taskList.remove(i);
                    System.out.println("task deleted ID : " + i);
                } else {
                    System.out.println("INVALID ID");
                }
                writeTasks(taskList);
            }
            // update
            else if (args[0].equals("update")) {
                int i = indexID(args[1], taskList);
                if (i != -1) {
                    taskList.get(i).task_update(args[2]);
                    System.out.println("task updated");
                } else {
                    System.out.println("INVALID ID");
                }
                writeTasks(taskList);
            }
            //mark-done
            else if (args[0].equals("mark-done")) {
                int i = indexID(args[1], taskList);
                if (i != -1) {
                    taskList.get(i).mark_done();
                    System.out.println("task is mark as done");
                } else {
                    System.out.println("INVALID ID");
                }
                writeTasks(taskList);
            }
            //mark-in-progress
            else if (args[0].equals("mark-in-progress")) {
                int i = indexID(args[1], taskList);
                if (i != -1) {
                    taskList.get(i).mark_in_progress();
                    System.out.println("task is marked as in-progress");
                } else {
                    System.out.println("INVALID ID");
                }
                writeTasks(taskList);
            }
            // task-detail
            else if (args[0].equals("task-detail")) {
                int i = indexID(args[1], taskList);
                if (i != -1) {
                    taskList.get(i).task_details();
                } else {
                    System.out.println("INVALID ID");
                }
            } else if (args[0].equals("help")){
                System.out.println(
                        """
                                to add a task : taskCLI add "task description"\s
                                list all the tasks : taskCLI list\s
                                list details of a task : taskCLI task-detail <task_id>\s
                                update task : taskCLI update <task_id> "new description"\s
                                mark task in-progress : taskCLI mark-in-progress <task_id>\s
                                mark task as done : taskCLI mark-done <task_id>\s
                                delete task : taskCLI delete <task_id>\s
                                command menu : taskCLI help"""
                );
            } else {
                System.out.println("INVALID COMMAND");
                System.out.println("enter \"help\" for command menu");
            }
        }
    }

    static int indexID(String id, ArrayList<Task> taskList){
        for (int i = 0; i < taskList.size(); i++) {
            if (taskList.get(i).getTask_id() == Integer.parseInt(id)){
                return i;
            }
        }
        return -1;
    }

    // writeTasks
    static void writeTasks(ArrayList<Task> tasklist){
        Gson gson = new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .setPrettyPrinting()
                .create();
        try (Writer taskWriter = new FileWriter("taskFile.json")){
            gson.toJson(tasklist, taskWriter);
        } catch (IOException E) {
            System.out.println("error writing to taskFile");
        }
    }
    // readTasks
    static ArrayList<Task> readTasks(){
        ArrayList<Task> tasklist = new ArrayList<>();
//
        Gson gson = new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .setPrettyPrinting()
                .create();
        try (Reader taskReader = new FileReader("taskFile.json")){
            Type taskListType = new TypeToken<ArrayList<Task>>(){}.getType();
            // TODO : LOADED LINE, LEARN ABOUT IT
            tasklist = gson.fromJson(taskReader, taskListType);

            if (tasklist == null){
                tasklist = new ArrayList<>();
            }

            //sync task_ID with ID_copy
            for (Task task : tasklist){
                if (task.getTask_id() != Task.getStaticTask_id()){
                    Task.setStaticTask_id(task.getTask_id());
                }
            }
        } catch (FileNotFoundException E){

        } catch (IOException E) {
            System.out.println("error reading taskFile");
        }
        return tasklist;
    }
}
