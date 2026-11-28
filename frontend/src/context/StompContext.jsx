import {createContext, useContext, useEffect, useState} from 'react';
import {Client} from '@stomp/stompjs';
import {WS_URL} from '../utils/api';

export const StompContext = createContext(null);

// status: 'connecting' at start, 'connected', or 'lost' while the client keeps reconnecting.
export const StompProvider = ({children}) => {
    const [status, setStatus] = useState('connecting');
    const [client] = useState(() => new Client({
        brokerURL: WS_URL,
        reconnectDelay: 3000,
        onConnect: () => setStatus('connected'),
        onWebSocketClose: () => setStatus('lost'),
        onStompError: (frame) => console.error('STOMP error: ', frame),
    }));

    useEffect(() => {
        client.activate();
        return () => {
            client.deactivate();
        };
    }, [client]);

    return (
        <StompContext.Provider value={{client, connected: status === 'connected', status}}>
            {children}
        </StompContext.Provider>
    );
};

export const useStomp = () => useContext(StompContext);
