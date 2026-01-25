#  taskCLI docs
- the goal is to make a CLI task tracker following this [challenge](https://roadmap.sh/projects/task-tracker) 
- the main objective is to create a CLI tracker that
  1. takes tasks
     1. task description
     2. task status (done, in-progress, not-done)
  2. task operations
     1. update task description
     2. update task status
     3. delete task
  3. add these fields to each task
     1. task ID
     2. date and time of task created 
     3. date and time of task update
  4. filtering tasks
     1. search tasks by status
     2. search task by ID
  5. other operations
     1. list all tasks
  <br><br>
     
- the idea is to take command line args and work with them using `String[] args` 
- since tasks needs to be stored, i am choosing `ArrayList` as the data structure to store tasks
- each task object will have
  1. `static int task_ID` to generate new and unique but sequential task ID for each task
  2. `int id_copy` which is the copy of the objects task_ID but since its static all objects will share the same
        task_ID, hence whenever task_ID is needed for operations `id_copy` will be used
  3. `String task_description`
  4. `Status task_status` an enum class of all 3 statuses (`done`, `not_done`, `in_progress`)
  5. `task_dateAndTime` when task is created using `LocalDateTime` lib
  6. `task_updatedAt` using `LocalDateTime` lib
<br> <br>

- to make this project persistent, i am using simple file based persistence
  - where all task objects are written in a `.txt` file 
  - and whenever the program runs, all the pre-existing are read from the same file and converted into the memory
  - this is necessary as for a CLI project that uses command-line-arguments using `Strings[] args` will only run for one line
    - ```
        taskCLI add "Buy groceries"
        // program starts
        // will create an object in the memory
            // args[0] = add; args[1] = "Buy Groceries"
        // program ends and memory is wiped
      ```
      
## Task
- Each task object has :
  1. `static int task_ID` to generate new and unique but sequential task ID for each task
  2. `int id_copy` which is the copy of the objects task_ID but since its static all objects will share the same
     task_ID, hence whenever task_ID is needed for operations `id_copy` will be used
  3. `String task_description`
  4. `Status task_status` an enum class of all 3 statuses (`done`, `not_done`, `in_progress`)
  5. `task_dateAndTime` when task is created using `LocalDateTime` lib
  6. `task_updatedAt` using `LocalDateTime` lib
<br>
- the only constructor for Task takes task_description as parameter

### Task Methods
1. `task_details()` : prints the details(id, desc, status, date&time created) of an individual task
2. `task_update()` : fetches details(id, status) for individual items iterated over all the items using a for-loop
3. `task_update(String desc)` : updates the desc and updatedAt for an individual task
4. `mark_in_progress()` : updates the status to `in_progress` and updatedAt 
5. `mark_done()` : updates the status to `done` and updatedAt 
<br><br>
6. `static Task fromFile(int id,
            String description,                        
            Status status,
            LocalDateTime createdAt,
            LocalDateTime updatedAt)`: 
    - **this is the most important method in Task responsible for creating a Task object after reading the `taskFile.txt`**
    - it takes all these fields from `Main.readTasks()` which reads the file and convert the strings into usable data types.
    - `fromFile` makes a Task object and assigns them all the values provided as parameters
      - this is the reason why none of the fields in Task are `final`
    - it also syncs the static id generator `task_ID` with the IDs of the pre-existing objects
    - **this method would have been fine if it was non-static but it is not recommended**
      - In this project, a static factory method is preferred over using a constructor for loading tasks 
        because it makes the intent of object creation explicit. While constructors in Java do not have names 
        and therefore cannot convey why an object is being created, a method like Task.fromFile(...) clearly 
        communicates that the object is being reconstructed from persistent storage, not newly created via the 
        CLI. Making the method static is natural because no Task instance exists before loading; 
        the creation logic belongs to the class itself rather than an object. This approach improves readability, 
        avoids ambiguity between “new” and “loaded” tasks, centralizes reconstruction logic, 
        and aligns with best practices recommended in Effective Java.
## Main methods
1. `static int indexID(String ID, ArrayList<Task> tasklist)`: 
   - takes the command-line-argument for the ID of a task entered by the user (string)
   - converts the string ID to int and iterates over the `tasklist` to get the task with the same ID using a for-loop
     - this is because the ID of a task is defined in the object and can be different from the index of the object stored in the arraylist
       - this helps tackle the problem of deletion and still maintaining the same ID as if the IDs were the index of the object in the arraylist and an object is deleted in the middle, the right half of the objects will have their IDs changed 
       - hence using the index as ID is subject to constant change 
<br><br>
2. `static void writeTasks(ArrayList<Task> tasklist)` :
    - **this is where the writing in file is done**
    - it takes the `BufferedWriter` and passes `taskFile.txt` using the `FileWriter`
      - since FileWriter can throw exceptions, its is enclosed in a try-catch
      - `try-with-resources` syntax is being used here which closes the BufferedWriter object once all work is done hence no `.close()` is needed
    - it iterates for all the Task objects present in the arraylist using for-loop
    - it takes all the Task instance variables and writes them in the file separated by `|`
    - **each newline is more the next object**
<br><br>
3. `static ArrayList<Task> readTasks()` : 
   - **this is responsible for reading strings from the file and converting it to usable data types and passing them to `Task.fromFile()` method where it is converted to an object**
   - **it returns the arraylist which has all the pre-existing Task objects read and converted to objects from the `taskFile.txt`**
   - it uses `BufferedReader` and `FileReader` to read the file
     - it is also surrounded by try-catch and uses try-with-resources syntax, hence there is no `.close()`
       - `FileNotFoudnException` is used to prevent error when the file hasnt been created
   - it uses a while loops to read each line until there is no line left (`null`) using the `.readLine()` method
     - readLine method reads until it sees a newline character `\n`, then it returns the string it just read
     - in the next iteration it starts from the next line
   - the line read is spilt by `|` using regex and all the substrings are stored in a String[]
   - using the index, each string stored is converted into usable data types
     - this is possible because the strings written in the `taskFile.txt` follows a rule
       - ```
            id | description | status | createdAt | updatedAt 
         ```
   - these values are passed to `Task.fromFile()` which returns a Task object which is added to the arraylist, essentially loading the objects from the file back to memory so the user can access them
   - ![cycle](persistenceFileIO1.jpg)

# Persistence 
- file is read everytime the program runs
- only the operations that `add`, `delete` or `update` the Task objects write the file
    
    ### Text-Based Persistence 
  - > Main.java
    - ```java
          // writeTasks
      static void writeTasks(ArrayList<Task> tasklist){
          try(BufferedWriter taskWriter = new BufferedWriter(new FileWriter("taskFile.txt"))) {
              for (Task task : tasklist){
                  taskWriter.write(
                          task.getTask_id() + "|" +
                          task.task_description + "|" +
                          task.task_status + "|" +
                          task.task_dateAndTime + "|" +
                          task.task_updatedAt + "|"
                  );
                  taskWriter.newLine();
              }
              // taskWriter.close(); TODO : redundant why?
              // REASON : cus we are using reader and writer with try-with-resources which closes it automatically when the block ends
          } catch (IOException E) {
              System.out.println("error writing to taskFile");
          }
      }
      // readTasks
      static ArrayList<Task> readTasks(){
          ArrayList<Task> tasklist = new ArrayList<>();

          try (BufferedReader taskReader = new BufferedReader(new FileReader("taskFile.txt"))){
              String line;
              while ((line = taskReader.readLine()) != null){
                  // readline starts from the next line in each iteration
                  String[] taskFields = line.split("\\|");
                  int id = Integer.parseInt(taskFields[0]);
                  String description = taskFields[1];
                  Status status = Status.valueOf(taskFields[2]);
                  LocalDateTime createdAt = LocalDateTime.parse(taskFields[3]);
                  LocalDateTime updatedAt =
                          taskFields[4].equals("null") ? null : LocalDateTime.parse(taskFields[4]);

                  Task task = Task.fromFile(id, description, status, createdAt, updatedAt);
                  tasklist.add(task);
              }

          } catch (FileNotFoundException E){

          } catch (IOException E) {
              System.out.println("error reading taskFile");
          }
          return tasklist;
      }
      ```
  - > Task.java
    - ```java
        // create object from file
      static Task fromFile(
      int id,
      String description,
      Status status,
      LocalDateTime createdAt,
      LocalDateTime updatedAt
      ){
      Task task = new Task(description);
      task.id_copy = id;
      task.task_status = status;
      task.task_dateAndTime = createdAt;
      task.task_updatedAt = updatedAt;

        if (id > task_id){
            task_id = id;
        }

        return task;
      }        
      ```
    