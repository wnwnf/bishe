import SockJS from 'sockjs-client';
import { Client } from '@stomp/stompjs';

class WebSocketService {
  constructor() {
    this.stompClient = null;
    this.connected = false;
    this.subscriptions = new Map();
  }

  connect() {
    return new Promise((resolve, reject) => {
      this.stompClient = new Client({
        webSocketFactory: () => new SockJS('/ws-runtime'),
        connectHeaders: {},
        debug: (str) => {
          console.log('STOMP debug:', str);
        },
        reconnectDelay: 5000,
        heartbeatIncoming: 4000,
        heartbeatOutgoing: 4000,
      });

      this.stompClient.onConnect = () => {
        this.connected = true;
        console.log('WebSocket connected');
        resolve();
      };

      this.stompClient.onStompError = (frame) => {
        console.error('WebSocket error:', frame);
        reject(new Error('WebSocket connection error'));
      };

      this.stompClient.activate();
    });
  }

  subscribe(destination, callback) {
    if (!this.connected || !this.stompClient) {
      console.warn('WebSocket not connected');
      return null;
    }

    const subscription = this.stompClient.subscribe(destination, (message) => {
      try {
        const data = JSON.parse(message.body);
        callback(data);
      } catch (e) {
        console.error('Error parsing message:', e);
      }
    });

    this.subscriptions.set(destination, subscription);
    return subscription;
  }

  unsubscribe(destination) {
    const subscription = this.subscriptions.get(destination);
    if (subscription) {
      subscription.unsubscribe();
      this.subscriptions.delete(destination);
    }
  }

  disconnect() {
    if (this.stompClient && this.connected) {
      this.subscriptions.forEach((sub) => sub.unsubscribe());
      this.subscriptions.clear();
      this.stompClient.deactivate();
      this.connected = false;
      console.log('WebSocket disconnected');
    }
  }
}

export default new WebSocketService();
