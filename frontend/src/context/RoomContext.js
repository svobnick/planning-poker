import {createContext, useContext} from 'react';

// {roomId, userId, task, result, updateTaskName}
export const RoomContext = createContext(null);

export const useRoom = () => useContext(RoomContext);
