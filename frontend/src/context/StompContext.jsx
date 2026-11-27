import React, { createContext, useContext, useEffect, useState } from 'react';
import { Client } from '@stomp/stompjs';

const StompContext = createContext(null);

export const StompProvider = ({ children }) => {
    const [client, setClient] = useState(null);
    const [connected, setConnected] = useState(false);

    useEffect(() => {
        const stompClient = new Client({
            brokerURL: 'ws://localhost:8090/poker',
            reconnectDelay: 5000,
        });

        stompClient.onConnect = () => {
            setConnected(true);
            console.log('STOMP connected');
        };

        stompClient.onStompError = (frame) => {
            console.error('STOMP error: ', frame);
        };

        stompClient.activate();

        setClient(stompClient);

        return () => {
            stompClient.deactivate();
        };
    }, []);

    return (
        <StompContext.Provider value={{ client, connected }}>
            {children}
        </StompContext.Provider>
    );
};

export const useStomp = () => {
    return useContext(StompContext);
};