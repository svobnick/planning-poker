import TextareaAutosize from 'react-textarea-autosize';

import '../styles/layout/_story.scss';
import {useRoom} from '../context/RoomContext';

const TaskComponent = () => {
    const {task, updateTaskName} = useRoom();

    return (
        <div className="task">
            <TextareaAutosize className="task__field"
                              placeholder="Task description"
                              minRows={2}
                              value={task.name}
                              onChange={(event) => updateTaskName(event.target.value)}/>
        </div>
    );
};

export default TaskComponent;
