import React, {useState, useEffect} from 'react';

import '../styles/layout/_story.scss';
import TextareaAutosize from 'react-textarea-autosize';
import {useLocation} from "react-router";
import {useStomp} from "../context/StompContext";


const TaskComponent = () => {
    const location = useLocation();
    const { client, connected } = useStomp();
    const [taskId, setTaskId] = useState("")
    const [taskname, setTaskName] = useState("")

    const onNameChange = (event) => {
        setTaskName(event.target.value);

        if (connected) {
            let payload = {
                taskId: taskId,
                taskname: event.target.value,
            };

            client.publish({
                destination: "/app/change-name",
                body: JSON.stringify(payload),
            });
        } else {
            console.error('STOMP is not connected');
        }
    }

    useEffect(() => {
        let room = location.state
        let task = location.state.task
        setTaskId(task.taskId)
        setTaskName(task.name)

        if (connected) {
            const subscription = client.subscribe(
                `/task/name/${room.roomId}`,
                (message) => {
                    const body = JSON.parse(message.body);
                    setTaskName(body);
                }
            );

            return () => {
                subscription.unsubscribe();
            };
        }
    }, [client, connected, location.state]);


    return (
        <div className="task">
            <TextareaAutosize className="task__field" placeholder="TaskComponent description" minRows={2}
                              onChange={onNameChange}/>
        </div>
    );
}

export default TaskComponent;