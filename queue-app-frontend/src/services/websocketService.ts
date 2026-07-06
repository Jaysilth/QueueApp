import { Client, IMessage } from '@stomp/stompjs';
import type { QueueUpdate } from '../types';

const WS_URL = import.meta.env.VITE_WS_URL || 'http://localhost:8080/ws';

class WebSocketService {
  private client: Client | null = null;
  private listeners: Map<string, Set<(update: QueueUpdate) => void>> = new Map();
  private connected = false;

  connect(): void {
    if (this.connected) return;

    this.client = new Client({
      brokerURL: WS_URL.replace(/^http/, 'ws'),
      reconnectDelay: 5000,
      onConnect: () => {
        this.connected = true;
        this.subscribeToQueue();
      },
      onDisconnect: () => {
        this.connected = false;
      },
    });

    this.client.activate();
  }

  disconnect(): void {
    this.client?.deactivate();
    this.connected = false;
  }

  private subscribeToQueue(): void {
    if (!this.client) return;

    this.client.subscribe('/topic/queue', (message: IMessage) => {
      const update: QueueUpdate = JSON.parse(message.body);
      this.notifyListeners('queue', update);
    });
  }

  on(event: string, callback: (update: QueueUpdate) => void): void {
    if (!this.listeners.has(event)) {
      this.listeners.set(event, new Set());
    }
    this.listeners.get(event)!.add(callback);
  }

  off(event: string, callback: (update: QueueUpdate) => void): void {
    this.listeners.get(event)?.delete(callback);
  }

  private notifyListeners(event: string, update: QueueUpdate): void {
    this.listeners.get(event)?.forEach((callback) => callback(update));
  }
}

export const wsService = new WebSocketService();
