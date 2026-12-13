import { Client } from '@stomp/stompjs';

export const createWebSocketClient = (onMessageReceived) => {
    const wsProtocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    const wsUrl = `${wsProtocol}//${window.location.host}/ws-native`;

    const client = new Client({
        brokerURL: wsUrl,
        reconnectDelay: 5000,
        onConnect: () => {
            console.log('WebSocket connected');
            client.subscribe('/topic/flats', (message) => {
                onMessageReceived(message.body);
            });
        },
        onStompError: (frame) => {
            console.error('STOMP error: ' + frame.headers['message']);
        },
    });
    client.activate();
    return client;
};