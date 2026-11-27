import {createContext, useContext, useEffect, useState} from 'react';
import {Client} from '@stomp/stompjs';
import {WS_URL} from '../utils/api';

const StompContext = createContext(null);

export const StompProvider = ({children}) => {
    const [connected, setConnected] = useState(false);
    const [client] = useState(() => new Client({
        brokerURL: WS_URL,
        reconnectDelay: 5000,
        onConnect: () => setConnected(true),
        onWebSocketClose: () => setConnected(false),
        onStompError: (frame) => console.error('STOMP error: ', frame),
    }));

    useEffect(() => {
        client.activate();
        return () => {
            client.deactivate();
        };
    }, [client]);

    return (
        <StompContext.Provider value={{client, connected}}>
            {children}
        </StompContext.Provider>
    );
};

export const useStomp = () => useContext(StompContext);
