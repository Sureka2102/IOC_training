
import { useState } from 'react';
import './App.css';

function App() {

    const [tasks, setTasks] = useState([]);
    const [task, setTask] = useState('');
    const [search, setSearch] = useState('');

    // Add Task
    const addTask = () => {
        if (task.trim() === '') {
            return;
        }

        const newTask = {
            id: Date.now(),
            name: task,
            completed: false
        };

        setTasks([...tasks, newTask]);
        setTask('');
    };

    // Delete Task
    const deleteTask = (id) => {
        setTasks(tasks.filter((t) => t.id !== id));
    };

    // Complete / Undo Task
    const toggleTask = (id) => {
        setTasks(
            tasks.map((t) =>
                t.id === id
                    ? { ...t, completed: !t.completed }
                    : t
            )
        );
    };

    // Clear All Tasks
    const clearAll = () => {
        setTasks([]);
    };

    // Search Task
    const filteredTasks = tasks.filter((t) =>
        t.name.toLowerCase().includes(search.toLowerCase())
    );

    // Task Count
    const totalTask = tasks.length;

    const completedTask = tasks.filter(
        (t) => t.completed
    ).length;

    const pendingTask = totalTask - completedTask;

    return (
        <div className="container">

            <h1>To Do App</h1>

            <h3>Total Task : {totalTask}</h3>

            <h3>Total Completed Task: {completedTask}</h3>

            <h3>Total Pending Task: {pendingTask}</h3>

            <hr />

            {/* Search Input */}
            <input
                type="text"
                placeholder="enter a search"
                value={search}
                onChange={(e) => setSearch(e.target.value)}
            />

            <br />

            {/* Add Task Input */}
            <input
                type="text"
                placeholder="enter a task"
                value={task}
                onChange={(e) => setTask(e.target.value)}
            />

            <button onClick={addTask}>Add</button>

            <button onClick={clearAll}>Clear All</button>

            <hr />

            {/* Display Tasks */}
            <ul>
                {filteredTasks.map((t) => (
                    <li key={t.id}>

                        <span
                            className={t.completed ? 'completed' : ''}
                        >
                            {t.name}
                        </span>

                        <button onClick={() => toggleTask(t.id)}>
                            {t.completed ? 'undo' : 'completed'}
                        </button>

                        <button onClick={() => deleteTask(t.id)}>
                            delete
                        </button>

                    </li>
                ))}
            </ul>

        </div>
    );
}

export default App;
