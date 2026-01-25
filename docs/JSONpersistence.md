- to make this write/read JSON files, `Gson API` is being used
- the idea is the same :
  1. user creates a Task object in the memory
  2. the object is written down in a JSON file `(serialization)`
  3. program ends and memory is erased
  4. when user re-runs the program JSON file is read to the memory, objects are created `(deserialization)`
  5. this loops

### Gson 
> `GsonBuilde()`, `registerTypeAdapter()`, `setPrettyPrinting()`, `TypeAdapter<T>`, `JsonWriter`, `JsonReader`, `toJson()`, `fromJson()`, `TypeToken()`,  `create()`
- essentially what we have to do convert the object/object data to strings and write them in the JSON file in the JSON structure
  - to do this `.toJson(object)` can be used 
- then we have to convert these strings to the object/object data
    - to do this `.fromJson()` can be used
- but since this project is a bit more complex, more specific methods are used

## Serialization (write)
```java
Gson gson = new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .setPrettyPrinting()
                .create();
```
- this is done but instead a modified Gson object is made using `GsonBuilder()`. These modifications are :
  - `.setPrettyPrinting()` : to form the JSON structure and not have all the objects in just one line
  - `.registerTypeAdapter()` : it is used to define custom logic for serialization and deserialization for specific data types (**here, it is used for `LocalDateTime`**)
  <br> `.create()` is used to create this modified GsonBuilder object
```java
Writer taskWriter = new FileWriter("taskFile.json")
```
- instead of using `BufferedWriter`, its super-class `Writer` is used because *Buffering* is performed by Gson and using BufferedWriter will be redundant. Though it wil still work.
  - **Buffering** : it is an efficient method to perform file I/O operations. Without buffering, every read/write operation performed may require a call to the OS to perform the action. <br>
    with buffering, a region in the *main memory* (RAM) is allocated to a `char[]` called `Buffer`, this array stores all the content written and only writes them in the file when the array is **filled**.
  <br> for reading, all the content from the file are stored in the array till the array is filled. 
    - writing/reading is done by `FileWriter`/`FileReader`
- since it can throw an error, it is wrapped around a try-catch and is written in try-resource syntax.
```java
gson.toJson(tasklist, taskWriter);
```
- it takes objects from the `tasklist`(arraylist) and writes them in `taskFile.json`(file) using `taskWriter`(FileWriter) in JSON format using `gson`(GsonBuilder).

### Type Adapter
```java
.registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
```
- this is used to define custom logic to read/write LocalDateTime objects, since this is a special kind of data type, we are required to configure unlike for general data types like int or String
- it takes `Type` or `Class` as the first argument which tells about the specific class/type a custom logic must be performed on and `Type Adapter object` as the second argument which defines the custom logic.
  - the type adapter object must implement/extend `TypeAdapter`, `JsonSerializer`, `JsonDeserializer` or `InstanceCreator`

### LocalDateTimeAdapter
1. **read** :
```java
@Override
public void write(JsonWriter jsonWriter, LocalDateTime localDateTime) throws IOException {
        if (localDateTime == null){
            jsonWriter.nullValue(); // null datetime -> null
        } else {
            jsonWriter.value(localDateTime.toString()); // datetime value -> string
        }
    }
```
- if the `LocalDateTime` object is `null`, write null in the file using `.nullValue()`, else convert the value to string and then write it in the file.

2. **write** :
```java
@Override
    public LocalDateTime read(JsonReader jsonReader) throws IOException {
        if (jsonReader.peek() == null){
            return null;
        }
        return LocalDateTime.parse(jsonReader.nextString());
    }
```
- using `.peek()` if the next JSON token is null, return a `null` value to LocalDateTime object else, parse the string and convert it to `LocalDateTime` object and return it.

## Deserialization (read)
- the theory is same, create objects from file data and store them in memory in a collection(arraylist)

```java
Reader taskReader = new FileReader("taskFile.json");
```
- Gson takes care of buffering and hence `BufferedReader` would be redundant
- it is again surrounded by try-catch and uses try-resource syntax

### circumventing type-erasure
```java
tasklist = gson.fromJson(taskReader, taskListType);
```
- `.fromJson()` needs `FileReader`(taskReader) and the `type` of objects it will create (*Task*)

```java
Type taskListType = new TypeToken<ArrayList<Task>>(){}.getType();
```
- to get the type of the object (*Task*) we need to preserve the `generic` information of the arrayList(*taskList*).
- at runtime, Java erases the generic information, so `ArrayList<Task>` will just be `ArrayList` but the type of the arraylist is needed to read the file.
- to prevent `type erasure`, the generic is stored in `taskListType` which is of type `Type interface`.
- this is done using the `TypeToken abstract` class **which creates an anonymous concrete class of type TypeToken and creates one single of that anonymous class**
  - ```java
    class anonClass extends TypeToken<ArrayList<Task>>() {
    //empty body
    //representation only
    }
    ```
    - this anonymous class *cant be accessed* as it does not have a name but the object of this class *can be accessed* by the variable it is assigned to (taskListType)
- java preserves class definitions/metadata which can be used to preserve the generic type, i.e, `Task` from `class anonClass extends TypeToken<ArrayList<Task>>(){}` is preserved 
  - this happens using the `.getType()` method defined in the `TypeToken` abstract class which this *anonClass* extends, hence when `.getType()` is used, internally this is implemented
    - ```java
        ((ParameterizedType) this.getClass().getGenericSuperclass()).getActualTypeArguments()[0];
      ```
    - this stores `Task` as `ParameterizedType` in `taskListType`

### Gson can return `null`
- if the file is *empty* or contains *null*, Gson will return `null`, hence to not have an arraylist with null, we just create a new arraylist
```java
    if (tasklist == null){
        tasklist = new ArrayList<>();
    }
```
- this prevents exceptions.