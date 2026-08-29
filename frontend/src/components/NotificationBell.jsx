import { useCallback, useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';
import * as notificationService from '../services/notificationService.js';
import './NotificationBell.css';

// Visible notification indicator for Accounts and Technical (spec section
// 5/29). The write side has existed since Phase 5 (project activation) and
// Phase 6 (payment completion) - this component is purely the read side.
export default function NotificationBell() {
  const [open, setOpen] = useState(false);
  const [notifications, setNotifications] = useState([]);
  const [unreadCount, setUnreadCount] = useState(0);
  const navigate = useNavigate();
  const { employee } = useAuth();

  const refresh = useCallback(() => {
    notificationService.getNotifications(true).then((unread) => setUnreadCount(unread.length)).catch(() => {});
  }, []);

  useEffect(() => {
    refresh();
  }, [refresh]);

  async function handleToggle() {
    const next = !open;
    setOpen(next);
    if (next) {
      try {
        setNotifications(await notificationService.getNotifications(false));
      } catch {
        setNotifications([]);
      }
    }
  }

  async function handleClick(notification) {
    if (!notification.read) {
      try {
        await notificationService.markRead(notification.id);
        setNotifications((list) =>
          list.map((n) => (n.id === notification.id ? { ...n, read: true } : n))
        );
        refresh();
      } catch {
        // if marking read fails, still navigate - not worth blocking on
      }
    }

    // Both departments now have a per-project detail page (Technical since
    // Phase 7, Accounts since Phase 10) - route straight to it.
    if (employee?.role === 'TECHNICAL') {
      navigate(`/technical/projects/${notification.projectId}`);
    } else if (employee?.role === 'ACCOUNTS') {
      navigate(`/accounts/projects/${notification.projectId}`);
    }
    setOpen(false);
  }

  return (
    <div className="notif">
      <button className="notif__trigger" aria-label="Notifications" onClick={handleToggle}>
        ?
        {unreadCount > 0 && <span className="notif__dot">{unreadCount}</span>}
      </button>

      {open && (
        <div className="notif__panel">
          {notifications.length === 0 && <p className="notif__empty">No notifications yet.</p>}
          {notifications.map((n) => (
            <button
              key={n.id}
              className={`notif__item${n.read ? '' : ' notif__item--unread'}`}
              onClick={() => handleClick(n)}
            >
              <span className="notif__item-message">{n.message}</span>
              <span className="notif__item-meta">{new Date(n.createdAt).toLocaleString()}</span>
            </button>
          ))}
        </div>
      )}
    </div>
  );
}
