import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import {
  createUserWithEmailAndPassword,
  onAuthStateChanged,
  sendEmailVerification,
  signInWithEmailAndPassword,
  signInWithPopup,
  signOut as firebaseSignOut,
  updateProfile as updateFirebaseAuthProfile,
  type User as FirebaseUser,
} from 'firebase/auth';
import {
  collection,
  deleteDoc,
  doc,
  getDoc,
  getDocs,
  increment,
  limit,
  onSnapshot,
  orderBy,
  query,
  serverTimestamp,
  setDoc,
  updateDoc,
  where,
  writeBatch,
} from 'firebase/firestore';
import {
  AppTab,
  type AvatarConfig,
  type AvatarMood,
  type ChatMessage,
  type ChatThread,
  type Friendship,
  MessageType,
  shortId,
  type SnapPayload,
  type StoryItem,
  type TextitStateSnapshot,
  type UserProfile,
} from '../types/models';
import { randomAvatarConfig } from '../lib/avatarPresets';
import {
  auth,
  db,
  googleProvider,
  handleFirestoreError,
  OperationType,
} from '../lib/firebase';

export interface PendingMedia {
  sourceResKey: string | null;
  sourceUri: string | null;
}

export interface ActiveSnapView {
  message: ChatMessage;
  isReplay: boolean;
}

export function friendshipDocId(a: string, b: string): string {
  return [a, b].sort().join('__');
}

export function friendshipBetween(
  a: string,
  b: string,
  list: Friendship[]
): Friendship | undefined {
  return list.find(
    (f) => (f.userA === a && f.userB === b) || (f.userA === b && f.userB === a)
  );
}

export function isFriends(a: string, b: string, list: Friendship[]): boolean {
  return friendshipBetween(a, b, list)?.status === 'accepted';
}

const USERNAME_REGEX = /^[a-z0-9._]{3,20}$/;

export function useTextitStore() {
  const [authReady, setAuthReady] = useState(false);
  const [firebaseUser, setFirebaseUser] = useState<FirebaseUser | null>(null);
  const [profileLoaded, setProfileLoaded] = useState(false);

  const [users, setUsers] = useState<UserProfile[]>([]);
  const [friendships, setFriendships] = useState<Friendship[]>([]);
  const [threads, setThreads] = useState<ChatThread[]>([]);
  const [threadMessages, setThreadMessages] = useState<ChatMessage[]>([]);
  const [stories, setStories] = useState<StoryItem[]>([]);

  const [authError, setAuthError] = useState<string | null>(null);
  const [authBusy, setAuthBusy] = useState(false);
  const [emailVerified, setEmailVerified] = useState(false);
  const [pendingHandle, setPendingHandle] = useState('');
  const [activeTab, setActiveTab] = useState<AppTab>(AppTab.CHATS);
  const [selectedThreadId, setSelectedThreadId] = useState<string | null>(null);
  const [mobileChatOpen, setMobileChatOpen] = useState(false);
  const [showRightDrawer, setShowRightDrawer] = useState(true);
  const [showAvatarEditor, setShowAvatarEditor] = useState(false);
  const [viewingProfileUserId, setViewingProfileUserId] = useState<string | null>(null);
  const [searchQuery, setSearchQuery] = useState('');
  const [replyingTo, setReplyingTo] = useState<ChatMessage | null>(null);
  const [pendingMedia, setPendingMedia] = useState<PendingMedia | null>(null);
  const [activeSnapView, setActiveSnapView] = useState<ActiveSnapView | null>(null);
  const [activeStoryAuthorId, setActiveStoryAuthorId] = useState<string | null>(null);
  const [showGroupModal, setShowGroupModal] = useState(false);
  const [editingGroupThreadId, setEditingGroupThreadId] = useState<string | null>(null);
  const [toastMessage, setToastMessage] = useState<string | null>(null);
  const toastTimer = useRef<number | null>(null);

  const showToast = useCallback((msg: string) => {
    setToastMessage(msg);
    if (toastTimer.current) window.clearTimeout(toastTimer.current);
    toastTimer.current = window.setTimeout(() => {
      setToastMessage((prev) => (prev === msg ? null : prev));
    }, 2800);
  }, []);

  useEffect(() => {
    return () => {
      if (toastTimer.current) window.clearTimeout(toastTimer.current);
    };
  }, []);

  // Auth listener
  useEffect(() => {
    const unsub = onAuthStateChanged(auth, (fbUser) => {
      setFirebaseUser(fbUser);
      setEmailVerified(Boolean(fbUser?.emailVerified));
      setAuthReady(true);
      if (!fbUser) {
        setProfileLoaded(false);
        setEmailVerified(false);
        setPendingHandle('');
        setUsers([]);
        setFriendships([]);
        setThreads([]);
        setThreadMessages([]);
        setStories([]);
        setSelectedThreadId(null);
        setMobileChatOpen(false);
        setShowAvatarEditor(false);
        setViewingProfileUserId(null);
      }
    });
    return unsub;
  }, []);

  const uid = firebaseUser?.uid ?? null;
  const userEmail = firebaseUser?.email ?? '';

  // Subscribe to current user profile document first (only when verified)
  const [ownProfile, setOwnProfile] = useState<UserProfile | null>(null);
  useEffect(() => {
    if (!authReady || !uid || !emailVerified) {
      setOwnProfile(null);
      setProfileLoaded(Boolean(authReady && uid && !emailVerified));
      return;
    }
    const path = `users/${uid}`;
    const unsub = onSnapshot(
      doc(db, 'users', uid),
      (snap) => {
        if (snap.exists()) {
          const d = snap.data() as Record<string, unknown>;
          setOwnProfile({
            id: String(d.id ?? uid),
            name: String(d.name ?? ''),
            username: String(d.username ?? ''),
            email: userEmail,
            bio: String(d.bio ?? ''),
            avatar: d.avatar as AvatarConfig,
            streakCount: Number(d.streakCount ?? 0),
            streakExpiringSoon: Boolean(d.streakExpiringSoon),
            isOnline: Boolean(d.isOnline),
            snapScore: Number(d.snapScore ?? 0),
            lastActiveLabel: String(d.lastActiveLabel ?? 'now'),
            joinedAt: Number(d.joinedAt ?? Date.now()),
          });
        } else {
          setOwnProfile(null);
        }
        setProfileLoaded(true);
      },
      (err) => {
        setProfileLoaded(true);
        handleFirestoreError(err, OperationType.GET, path);
      }
    );
    return unsub;
  }, [authReady, uid, emailVerified, userEmail]);

  const hasProfile = Boolean(ownProfile);

  // Realtime listeners (strictly gated on auth + verified + existing profile)
  useEffect(() => {
    if (!authReady || !uid || !emailVerified || !hasProfile) return;

    const unsubUsers = onSnapshot(
      query(
        collection(db, 'users'),
        where('isDiscoverable', '==', true),
        limit(50)
      ),
      (snap) => {
        const list: UserProfile[] = snap.docs.map((docSnap) => {
          const d = docSnap.data() as Record<string, unknown>;
          return {
            id: String(d.id ?? docSnap.id),
            name: String(d.name ?? ''),
            username: String(d.username ?? ''),
            email: docSnap.id === uid ? userEmail : '',
            bio: String(d.bio ?? ''),
            avatar: d.avatar as AvatarConfig,
            streakCount: Number(d.streakCount ?? 0),
            streakExpiringSoon: Boolean(d.streakExpiringSoon),
            isOnline: Boolean(d.isOnline),
            snapScore: Number(d.snapScore ?? 0),
            lastActiveLabel: String(d.lastActiveLabel ?? 'now'),
            joinedAt: Number(d.joinedAt ?? Date.now()),
          };
        });
        setUsers(list);
      },
      (err) => handleFirestoreError(err, OperationType.LIST, 'users')
    );

    const unsubFriendships = onSnapshot(
      query(
        collection(db, 'friendships'),
        where('memberIds', 'array-contains', uid),
        limit(100)
      ),
      (snap) => {
        const list: Friendship[] = snap.docs.map((docSnap) => {
          const d = docSnap.data() as Record<string, unknown>;
          return {
            userA: String(d.userA),
            userB: String(d.userB),
            status: d.status === 'accepted' ? 'accepted' : 'pending',
            requestedBy: String(d.requestedBy),
            streakCount: Number(d.streakCount ?? 0),
            streakExpiringSoon: Boolean(d.streakExpiringSoon),
          };
        });
        setFriendships(list);
      },
      (err) => handleFirestoreError(err, OperationType.LIST, 'friendships')
    );

    const unsubThreads = onSnapshot(
      query(
        collection(db, 'threads'),
        where('memberIds', 'array-contains', uid),
        limit(50)
      ),
      (snap) => {
        const list: ChatThread[] = snap.docs
          .map((docSnap) => {
            const d = docSnap.data() as Record<string, unknown>;
            return {
              id: String(d.id ?? docSnap.id),
              isGroup: Boolean(d.isGroup),
              title: String(d.title ?? 'Chat'),
              memberIds: Array.isArray(d.memberIds) ? (d.memberIds as string[]) : [],
              adminId: typeof d.adminId === 'string' ? d.adminId : null,
              groupEmoji: String(d.groupEmoji ?? '👋'),
              lastMessagePreview: String(d.lastMessagePreview ?? ''),
              lastMessageTime: Number(d.lastMessageTime ?? 0),
              unreadByUser: (d.unreadByUser as Record<string, number>) ?? {},
            };
          })
          .sort((a, b) => b.lastMessageTime - a.lastMessageTime);
        setThreads(list);
      },
      (err) => handleFirestoreError(err, OperationType.LIST, 'threads')
    );

    const unsubStories = onSnapshot(
      query(
        collection(db, 'stories'),
        where('audienceIds', 'array-contains', uid),
        limit(50)
      ),
      (snap) => {
        const list: StoryItem[] = snap.docs
          .map((docSnap) => {
            const d = docSnap.data() as Record<string, unknown>;
            return {
              id: String(d.id ?? docSnap.id),
              userId: String(d.userId),
              authorName: String(d.authorName ?? ''),
              timestamp: Number(d.timestamp ?? 0),
              caption: String(d.caption ?? ''),
              sourceResKey: typeof d.sourceResKey === 'string' ? d.sourceResKey : null,
              sourceUri: typeof d.sourceUri === 'string' ? d.sourceUri : null,
              filter: d.filter as StoryItem['filter'],
              doodles: Array.isArray(d.doodles) ? (d.doodles as StoryItem['doodles']) : [],
              stickers: Array.isArray(d.stickers) ? (d.stickers as StoryItem['stickers']) : [],
              viewedByIds: Array.isArray(d.viewedByIds) ? (d.viewedByIds as string[]) : [],
            };
          })
          .sort((a, b) => b.timestamp - a.timestamp);
        setStories(list);
      },
      (err) => handleFirestoreError(err, OperationType.LIST, 'stories')
    );

    return () => {
      unsubUsers();
      unsubFriendships();
      unsubThreads();
      unsubStories();
    };
  }, [authReady, uid, emailVerified, hasProfile, userEmail]);

  // Select first thread automatically on desktop when threads arrive
  const effectiveThreadId = selectedThreadId ?? (threads[0]?.id ?? null);

  // Subscribe to messages for the active thread
  useEffect(() => {
    if (!authReady || !uid || !emailVerified || !hasProfile || !effectiveThreadId) {
      setThreadMessages([]);
      return;
    }
    const path = `threads/${effectiveThreadId}/messages`;
    const unsub = onSnapshot(
      query(
        collection(db, 'threads', effectiveThreadId, 'messages'),
        orderBy('timestamp', 'asc'),
        limit(100)
      ),
      (snap) => {
        const list: ChatMessage[] = snap.docs.map((docSnap) => {
          const d = docSnap.data() as Record<string, unknown>;
          return {
            id: String(d.id ?? docSnap.id),
            threadId: String(d.threadId ?? effectiveThreadId),
            senderId: String(d.senderId ?? ''),
            senderName: String(d.senderName ?? ''),
            type: d.type as MessageType,
            text: String(d.text ?? ''),
            timestamp: Number(d.timestamp ?? 0),
            isSaved: Boolean(d.isSaved),
            replyToId: typeof d.replyToId === 'string' ? d.replyToId : null,
            replyPreview: typeof d.replyPreview === 'string' ? d.replyPreview : null,
            replySenderName: typeof d.replySenderName === 'string' ? d.replySenderName : null,
            reactions: (d.reactions as Record<string, number>) ?? {},
            snap: (d.snap as SnapPayload | null) ?? null,
            stickerMood: (d.stickerMood as AvatarMood | null) ?? null,
          };
        });
        setThreadMessages(list);
      },
      (err) => handleFirestoreError(err, OperationType.LIST, path)
    );
    return unsub;
  }, [authReady, uid, emailVerified, hasProfile, effectiveThreadId]);

  const data: TextitStateSnapshot = useMemo(
    () => ({
      activeUserId: uid,
      accounts: [],
      users: ownProfile
        ? users.some((u) => u.id === ownProfile.id)
          ? users
          : [ownProfile, ...users]
        : users,
      friendships,
      threads,
      messages: threadMessages,
      stories,
    }),
    [uid, ownProfile, users, friendships, threads, threadMessages, stories]
  );

  const currentUser = ownProfile;

  const clearAuthError = useCallback(() => setAuthError(null), []);

  // --- Auth ---
  const formatAuthError = (err: unknown): string => {
    const code =
      typeof err === 'object' && err !== null && 'code' in err
        ? String((err as { code: unknown }).code)
        : '';
    switch (code) {
      case 'auth/operation-not-allowed':
        return 'Email/Password sign-in is not enabled yet in Firebase Console (Authentication → Sign-in method → Email/Password).';
      case 'auth/email-already-in-use':
        return 'An account with this email already exists.';
      case 'auth/invalid-email':
        return 'Please enter a valid email address.';
      case 'auth/weak-password':
        return 'Password must be at least 6 characters.';
      case 'auth/invalid-credential':
      case 'auth/wrong-password':
      case 'auth/user-not-found':
        return 'Incorrect email or password.';
      case 'auth/too-many-requests':
        return 'Too many attempts. Please wait a moment and try again.';
      default: {
        const msg = err instanceof Error ? err.message : 'Authentication failed.';
        return msg.replace('Firebase: ', '');
      }
    }
  };

  const signInWithGoogle = useCallback(async () => {
    setAuthError(null);
    setAuthBusy(true);
    try {
      await signInWithPopup(auth, googleProvider);
    } catch (err) {
      setAuthError(formatAuthError(err));
    } finally {
      setAuthBusy(false);
    }
  }, []);

  const signUpWithEmail = useCallback(
    async (nameRaw: string, usernameRaw: string, emailRaw: string, password: string) => {
      const name = nameRaw.trim().slice(0, 40);
      const handleClean = usernameRaw.trim().replace(/^@/, '').toLowerCase();
      const email = emailRaw.trim().toLowerCase();
      if (name.length < 2) {
        setAuthError('Please enter your name.');
        return;
      }
      if (!USERNAME_REGEX.test(handleClean)) {
        setAuthError('Username must be 3–20 letters, numbers, dots, or underscores.');
        return;
      }
      if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
        setAuthError('Please enter a valid email address.');
        return;
      }
      if (password.length < 6) {
        setAuthError('Password must be at least 6 characters.');
        return;
      }
      setAuthError(null);
      setAuthBusy(true);
      try {
        const cred = await createUserWithEmailAndPassword(auth, email, password);
        await updateFirebaseAuthProfile(cred.user, { displayName: name });
        setPendingHandle(handleClean);
        try {
          await sendEmailVerification(cred.user);
          showToast('Verification link sent — check your inbox!');
        } catch {
          showToast('Account created — verify your email to continue.');
        }
      } catch (err) {
        setAuthError(formatAuthError(err));
      } finally {
        setAuthBusy(false);
      }
    },
    [showToast]
  );

  const signInWithEmail = useCallback(async (emailRaw: string, password: string) => {
    const email = emailRaw.trim().toLowerCase();
    if (!email || !password) {
      setAuthError('Enter your email and password.');
      return;
    }
    setAuthError(null);
    setAuthBusy(true);
    try {
      await signInWithEmailAndPassword(auth, email, password);
    } catch (err) {
      setAuthError(formatAuthError(err));
    } finally {
      setAuthBusy(false);
    }
  }, []);

  const resendVerificationEmail = useCallback(async () => {
    const fb = auth.currentUser;
    if (!fb) return;
    setAuthBusy(true);
    setAuthError(null);
    try {
      await sendEmailVerification(fb);
      showToast('Verification email resent!');
    } catch (err) {
      setAuthError(formatAuthError(err));
    } finally {
      setAuthBusy(false);
    }
  }, [showToast]);

  const refreshVerificationStatus = useCallback(async () => {
    const fb = auth.currentUser;
    if (!fb) return;
    setAuthBusy(true);
    setAuthError(null);
    try {
      await fb.reload();
      await fb.getIdToken(true);
      const verified = Boolean(auth.currentUser?.emailVerified);
      setEmailVerified(verified);
      if (verified) {
        setProfileLoaded(false);
        showToast('Email verified!');
      } else {
        setAuthError('Email is not verified yet. Open the link in your inbox and try again.');
      }
    } catch (err) {
      setAuthError(formatAuthError(err));
    } finally {
      setAuthBusy(false);
    }
  }, [showToast]);

  const completeProfileSetup = useCallback(
    async (nameRaw: string, usernameRaw: string) => {
      const fb = auth.currentUser;
      if (!fb) return;
      const name = nameRaw.trim().slice(0, 40);
      const usernameLower = usernameRaw.trim().replace(/^@/, '').toLowerCase();

      if (name.length < 2) {
        setAuthError('Please enter your name (at least 2 characters).');
        return;
      }
      if (!USERNAME_REGEX.test(usernameLower)) {
        setAuthError('Username must be 3–20 letters, numbers, dots, or underscores.');
        return;
      }

      setAuthBusy(true);
      setAuthError(null);
      try {
        const claimRef = doc(db, 'usernames', usernameLower);
        const existingClaim = await getDoc(claimRef);
        if (existingClaim.exists() && existingClaim.data().userId !== fb.uid) {
          setAuthError('That username is already taken.');
          return;
        }

        const nowMs = Date.now();
        const batch = writeBatch(db);
        batch.set(claimRef, {
          usernameLower,
          userId: fb.uid,
          createdAt: serverTimestamp(),
        });
        batch.set(doc(db, 'users', fb.uid), {
          id: fb.uid,
          name,
          username: `@${usernameLower}`,
          usernameLower,
          bio: '',
          avatar: randomAvatarConfig(),
          streakCount: 0,
          streakExpiringSoon: false,
          isOnline: true,
          isDiscoverable: true,
          snapScore: 0,
          lastActiveLabel: 'now',
          joinedAt: nowMs,
          createdAt: serverTimestamp(),
          updatedAt: serverTimestamp(),
        });
        batch.set(doc(db, 'users', fb.uid, 'private', 'info'), {
          uid: fb.uid,
          email: fb.email ?? '',
          createdAt: serverTimestamp(),
          updatedAt: serverTimestamp(),
        });
        await batch.commit();
        showToast(`Welcome to Textit, ${name.split(' ')[0]}!`);
      } catch (err) {
        handleFirestoreError(err, OperationType.WRITE, `users/${fb.uid}`);
      } finally {
        setAuthBusy(false);
      }
    },
    [showToast]
  );

  const signOut = useCallback(async () => {
    const currentId = auth.currentUser?.uid;
    try {
      if (currentId && ownProfile) {
        await updateDoc(doc(db, 'users', currentId), {
          isOnline: false,
          lastActiveLabel: 'offline',
          updatedAt: serverTimestamp(),
        });
      }
    } catch {
      // Ignore presence update errors during sign out
    }
    await firebaseSignOut(auth);
  }, [ownProfile]);

  const deleteActiveAccount = useCallback(async () => {
    const fb = auth.currentUser;
    if (!fb || !ownProfile) return;
    try {
      const usernameLower = ownProfile.username.replace(/^@/, '').toLowerCase();
      await deleteDoc(doc(db, 'users', fb.uid, 'private', 'info'));
      await deleteDoc(doc(db, 'usernames', usernameLower));
      await deleteDoc(doc(db, 'users', fb.uid));
      await firebaseSignOut(auth);
      showToast('Profile deleted from Textit');
    } catch (err) {
      handleFirestoreError(err, OperationType.DELETE, `users/${fb.uid}`);
    }
  }, [ownProfile, showToast]);

  // --- Profile ---
  const updateProfile = useCallback(
    async (nameRaw: string, bioRaw: string) => {
      if (!uid) return;
      const name = nameRaw.trim().slice(0, 40);
      const bio = bioRaw.trim().slice(0, 140);
      if (name.length < 2) {
        showToast('Name must be at least 2 characters');
        return;
      }
      try {
        await updateDoc(doc(db, 'users', uid), {
          name,
          bio,
          updatedAt: serverTimestamp(),
        });
        showToast('Profile updated');
      } catch (err) {
        handleFirestoreError(err, OperationType.UPDATE, `users/${uid}`);
      }
    },
    [uid, showToast]
  );

  const saveAvatar = useCallback(
    async (config: AvatarConfig) => {
      if (!uid) return;
      try {
        await updateDoc(doc(db, 'users', uid), {
          avatar: config,
          updatedAt: serverTimestamp(),
        });
        setShowAvatarEditor(false);
        showToast('Avatar saved');
      } catch (err) {
        handleFirestoreError(err, OperationType.UPDATE, `users/${uid}`);
      }
    },
    [uid, showToast]
  );

  const openAvatarEditor = useCallback(() => setShowAvatarEditor(true), []);
  const closeAvatarEditor = useCallback(() => setShowAvatarEditor(false), []);

  const openUserProfile = useCallback(
    (userId: string) => {
      if (userId === uid) {
        setActiveTab(AppTab.PROFILE);
        setMobileChatOpen(false);
        setShowAvatarEditor(false);
      } else {
        setViewingProfileUserId(userId);
      }
    },
    [uid]
  );
  const closeUserProfile = useCallback(() => setViewingProfileUserId(null), []);

  // --- Navigation ---
  const selectTab = useCallback((tab: AppTab) => {
    setActiveTab(tab);
    setShowAvatarEditor(false);
    if (tab !== AppTab.CHATS) setMobileChatOpen(false);
    if (tab !== AppTab.CAMERA) setPendingMedia(null);
  }, []);

  const toggleRightDrawer = useCallback(() => setShowRightDrawer((v) => !v), []);

  const openThread = useCallback(
    async (threadId: string, openFullScreenOnMobile = true) => {
      if (!uid) return;
      setSelectedThreadId(threadId);
      setMobileChatOpen(openFullScreenOnMobile);
      setActiveTab(AppTab.CHATS);
      setShowAvatarEditor(false);
      setViewingProfileUserId(null);
      setReplyingTo(null);

      const target = threads.find((t) => t.id === threadId);
      if (target && (target.unreadByUser[uid] ?? 0) > 0) {
        try {
          await updateDoc(doc(db, 'threads', threadId), {
            unreadByUser: { ...target.unreadByUser, [uid]: 0 },
            updatedAt: serverTimestamp(),
          });
        } catch (err) {
          handleFirestoreError(err, OperationType.UPDATE, `threads/${threadId}`);
        }
      }
    },
    [uid, threads]
  );

  const closeMobileChat = useCallback(() => {
    setMobileChatOpen(false);
    setReplyingTo(null);
  }, []);

  // --- Friends ---
  const acceptFriendRequest = useCallback(
    async (otherUserId: string) => {
      if (!uid) return;
      const other = users.find((u) => u.id === otherUserId);
      if (!other) return;
      const fid = friendshipDocId(uid, otherUserId);
      try {
        await updateDoc(doc(db, 'friendships', fid), {
          status: 'accepted',
          updatedAt: serverTimestamp(),
        });

        const existingThread = threads.find(
          (t) => !t.isGroup && t.memberIds.includes(uid) && t.memberIds.includes(otherUserId)
        );
        if (!existingThread) {
          const tid = shortId('t');
          await setDoc(doc(db, 'threads', tid), {
            id: tid,
            isGroup: false,
            title: other.name,
            memberIds: [uid, otherUserId],
            adminId: null,
            groupEmoji: '👋',
            lastMessagePreview: "You're now friends — say hi!",
            lastMessageTime: Date.now(),
            unreadByUser: {},
            createdAt: serverTimestamp(),
            updatedAt: serverTimestamp(),
          });
        }
        showToast(`You're now friends with ${other.name}`);
      } catch (err) {
        handleFirestoreError(err, OperationType.UPDATE, `friendships/${fid}`);
      }
    },
    [uid, users, threads, showToast]
  );

  const sendFriendRequest = useCallback(
    async (targetUserId: string) => {
      if (!uid || targetUserId === uid) return;
      const existing = friendshipBetween(uid, targetUserId, friendships);
      if (existing) {
        if (existing.status === 'pending' && existing.requestedBy !== uid) {
          await acceptFriendRequest(targetUserId);
        } else {
          showToast('Request already sent');
        }
        return;
      }
      const fid = friendshipDocId(uid, targetUserId);
      const [userA, userB] = [uid, targetUserId].sort();
      try {
        await setDoc(doc(db, 'friendships', fid), {
          id: fid,
          userA,
          userB,
          memberIds: [userA, userB],
          status: 'pending',
          requestedBy: uid,
          streakCount: 0,
          streakExpiringSoon: false,
          createdAt: serverTimestamp(),
          updatedAt: serverTimestamp(),
        });
        showToast('Friend request sent');
      } catch (err) {
        handleFirestoreError(err, OperationType.CREATE, `friendships/${fid}`);
      }
    },
    [uid, friendships, acceptFriendRequest, showToast]
  );

  const sendFriendRequestByUsername = useCallback(
    async (raw: string) => {
      if (!uid) return;
      const clean = raw.trim().replace(/^@/, '').toLowerCase();
      if (!clean) return;
      if (!USERNAME_REGEX.test(clean)) {
        showToast('Enter a valid @username (letters, numbers, dots, underscores)');
        return;
      }
      try {
        const claimSnap = await getDoc(doc(db, 'usernames', clean));
        if (!claimSnap.exists()) {
          showToast(`No account found for @${clean}.`);
          return;
        }
        const targetId = String(claimSnap.data().userId);
        if (targetId === uid) {
          showToast("That's your own username!");
          return;
        }
        await sendFriendRequest(targetId);
      } catch (err) {
        handleFirestoreError(err, OperationType.GET, `usernames/${clean}`);
      }
    },
    [uid, sendFriendRequest, showToast]
  );

  const removeFriend = useCallback(
    async (otherUserId: string) => {
      if (!uid) return;
      const fid = friendshipDocId(uid, otherUserId);
      try {
        await deleteDoc(doc(db, 'friendships', fid));
        setViewingProfileUserId(null);
        showToast('Friend removed');
      } catch (err) {
        handleFirestoreError(err, OperationType.DELETE, `friendships/${fid}`);
      }
    },
    [uid, showToast]
  );

  const startChatWithFriend = useCallback(
    async (otherUserId: string) => {
      if (!uid) return;
      const other = users.find((u) => u.id === otherUserId);
      if (!other) return;
      const existing = threads.find(
        (t) => !t.isGroup && t.memberIds.includes(uid) && t.memberIds.includes(otherUserId)
      );
      if (existing) {
        await openThread(existing.id, true);
        return;
      }
      const tid = shortId('t');
      try {
        await setDoc(doc(db, 'threads', tid), {
          id: tid,
          isGroup: false,
          title: other.name,
          memberIds: [uid, otherUserId],
          adminId: null,
          groupEmoji: '👋',
          lastMessagePreview: `Say hi to ${other.name.split(' ')[0]}`,
          lastMessageTime: Date.now(),
          unreadByUser: {},
          createdAt: serverTimestamp(),
          updatedAt: serverTimestamp(),
        });
        setSelectedThreadId(tid);
        setMobileChatOpen(true);
        setActiveTab(AppTab.CHATS);
        setViewingProfileUserId(null);
      } catch (err) {
        handleFirestoreError(err, OperationType.CREATE, `threads/${tid}`);
      }
    },
    [uid, users, threads, openThread]
  );

  // --- Messaging ---
  const sendTextMessage = useCallback(
    async (threadId: string, rawText: string) => {
      if (!ownProfile) return;
      const text = rawText.trim().slice(0, 1000);
      if (!text) return;
      const thread = threads.find((t) => t.id === threadId);
      if (!thread) return;
      const msgId = shortId('m');
      const now = Date.now();
      const reply = replyingTo;

      const unread: Record<string, number> = {};
      thread.memberIds.forEach((mid) => {
        unread[mid] = mid === ownProfile.id ? 0 : (thread.unreadByUser[mid] ?? 0) + 1;
      });

      setReplyingTo(null);
      try {
        const batch = writeBatch(db);
        batch.set(doc(db, 'threads', threadId, 'messages', msgId), {
          id: msgId,
          threadId,
          senderId: ownProfile.id,
          senderName: ownProfile.name,
          type: MessageType.TEXT,
          text,
          timestamp: now,
          isSaved: false,
          replyToId: reply?.id ?? null,
          replyPreview: reply
            ? reply.text
              ? reply.text.slice(0, 48)
              : reply.type === MessageType.SNAP
                ? 'Snap'
                : reply.stickerMood ?? 'Sticker'
            : null,
          replySenderName: reply?.senderName ?? null,
          reactions: {},
          snap: null,
          stickerMood: null,
          createdAt: serverTimestamp(),
        });
        batch.update(doc(db, 'threads', threadId), {
          lastMessagePreview: thread.isGroup
            ? `${ownProfile.name.split(' ')[0]}: ${text}`.slice(0, 180)
            : text.slice(0, 180),
          lastMessageTime: now,
          unreadByUser: unread,
          updatedAt: serverTimestamp(),
        });
        batch.update(doc(db, 'users', ownProfile.id), {
          snapScore: increment(1),
          updatedAt: serverTimestamp(),
        });
        await batch.commit();
      } catch (err) {
        handleFirestoreError(err, OperationType.WRITE, `threads/${threadId}/messages/${msgId}`);
      }
    },
    [ownProfile, threads, replyingTo]
  );

  const sendSticker = useCallback(
    async (threadId: string, mood: AvatarMood, badgeText: string, emoji: string) => {
      if (!ownProfile) return;
      const thread = threads.find((t) => t.id === threadId);
      if (!thread) return;
      const msgId = shortId('stk');
      const now = Date.now();
      const unread: Record<string, number> = {};
      thread.memberIds.forEach((mid) => {
        unread[mid] = mid === ownProfile.id ? 0 : (thread.unreadByUser[mid] ?? 0) + 1;
      });
      try {
        const batch = writeBatch(db);
        batch.set(doc(db, 'threads', threadId, 'messages', msgId), {
          id: msgId,
          threadId,
          senderId: ownProfile.id,
          senderName: ownProfile.name,
          type: MessageType.STICKER,
          text: badgeText,
          timestamp: now,
          isSaved: false,
          replyToId: null,
          replyPreview: null,
          replySenderName: null,
          reactions: {},
          snap: null,
          stickerMood: mood,
          createdAt: serverTimestamp(),
        });
        batch.update(doc(db, 'threads', threadId), {
          lastMessagePreview: `Sent ${emoji} sticker`,
          lastMessageTime: now,
          unreadByUser: unread,
          updatedAt: serverTimestamp(),
        });
        await batch.commit();
      } catch (err) {
        handleFirestoreError(err, OperationType.WRITE, `threads/${threadId}/messages/${msgId}`);
      }
    },
    [ownProfile, threads]
  );

  const toggleSaveMessage = useCallback(
    async (messageId: string) => {
      const msg = threadMessages.find((m) => m.id === messageId);
      if (!msg) return;
      try {
        await updateDoc(doc(db, 'threads', msg.threadId, 'messages', messageId), {
          isSaved: !msg.isSaved,
        });
      } catch (err) {
        handleFirestoreError(
          err,
          OperationType.UPDATE,
          `threads/${msg.threadId}/messages/${messageId}`
        );
      }
    },
    [threadMessages]
  );

  const toggleReaction = useCallback(
    async (messageId: string, emoji: string) => {
      const msg = threadMessages.find((m) => m.id === messageId);
      if (!msg) return;
      const updated = { ...msg.reactions };
      if ((updated[emoji] ?? 0) > 0) delete updated[emoji];
      else updated[emoji] = 1;
      try {
        await updateDoc(doc(db, 'threads', msg.threadId, 'messages', messageId), {
          reactions: updated,
        });
      } catch (err) {
        handleFirestoreError(
          err,
          OperationType.UPDATE,
          `threads/${msg.threadId}/messages/${messageId}`
        );
      }
    },
    [threadMessages]
  );

  // --- Camera / Snap ---
  const capturePendingMedia = useCallback(
    (sourceResKey: string | null, sourceUri: string | null) => {
      setPendingMedia({ sourceResKey, sourceUri });
    },
    []
  );
  const clearPendingMedia = useCallback(() => setPendingMedia(null), []);

  const sendSnap = useCallback(
    async (payload: SnapPayload, targetThreadIds: string[], postToStory: boolean) => {
      if (!ownProfile) return;
      const now = Date.now();
      let scoreGain = 0;

      const safeSourceUri =
        payload.sourceUri && payload.sourceUri.length <= 250_000 ? payload.sourceUri : null;
      const safeDoodles = payload.doodles.slice(0, 30);
      const safeStickers = payload.stickers.slice(0, 20);
      const safeCaption = payload.caption.slice(0, 200);

      try {
        const batch = writeBatch(db);

        for (const tid of targetThreadIds) {
          const thread = threads.find((t) => t.id === tid);
          if (!thread) continue;
          const msgId = shortId('snapmsg');
          const snapId = shortId('snap');
          const unread: Record<string, number> = {};
          thread.memberIds.forEach((mid) => {
            unread[mid] = mid === ownProfile.id ? 0 : (thread.unreadByUser[mid] ?? 0) + 1;
          });
          batch.set(doc(db, 'threads', tid, 'messages', msgId), {
            id: msgId,
            threadId: tid,
            senderId: ownProfile.id,
            senderName: ownProfile.name,
            type: MessageType.SNAP,
            text: safeCaption,
            timestamp: now,
            isSaved: false,
            replyToId: null,
            replyPreview: null,
            replySenderName: null,
            reactions: {},
            snap: {
              ...payload,
              id: snapId,
              sourceUri: safeSourceUri,
              caption: safeCaption,
              doodles: safeDoodles,
              stickers: safeStickers,
            },
            stickerMood: null,
            createdAt: serverTimestamp(),
          });
          batch.update(doc(db, 'threads', tid), {
            lastMessagePreview: 'Sent a Snap',
            lastMessageTime: now,
            unreadByUser: unread,
            updatedAt: serverTimestamp(),
          });
          scoreGain += 10;

          if (!thread.isGroup) {
            const otherId = thread.memberIds.find((id) => id !== ownProfile.id);
            if (otherId) {
              const f = friendshipBetween(ownProfile.id, otherId, friendships);
              if (f && f.status === 'accepted') {
                batch.update(doc(db, 'friendships', friendshipDocId(ownProfile.id, otherId)), {
                  streakCount: Math.max(1, f.streakCount + 1),
                  streakExpiringSoon: false,
                  updatedAt: serverTimestamp(),
                });
              }
            }
          }
        }

        if (postToStory) {
          const acceptedFriendIds = friendships
            .filter((f) => f.status === 'accepted')
            .map((f) => (f.userA === ownProfile.id ? f.userB : f.userA));
          const audienceIds = Array.from(new Set([ownProfile.id, ...acceptedFriendIds])).slice(
            0,
            100
          );
          const storyId = shortId('st');
          batch.set(doc(db, 'stories', storyId), {
            id: storyId,
            userId: ownProfile.id,
            authorName: ownProfile.name,
            audienceIds,
            timestamp: now,
            caption: safeCaption,
            sourceResKey: payload.sourceResKey,
            sourceUri: safeSourceUri,
            filter: payload.filter,
            doodles: safeDoodles,
            stickers: safeStickers,
            viewedByIds: [],
            createdAt: serverTimestamp(),
          });
          scoreGain += 15;
        }

        if (scoreGain > 0) {
          batch.update(doc(db, 'users', ownProfile.id), {
            snapScore: increment(scoreGain),
            updatedAt: serverTimestamp(),
          });
        }

        await batch.commit();
        setPendingMedia(null);
        if (targetThreadIds.length > 0) {
          setActiveTab(AppTab.CHATS);
          setSelectedThreadId(targetThreadIds[0]);
        } else if (postToStory) {
          setActiveTab(AppTab.STORIES);
        }
        const parts: string[] = [];
        if (targetThreadIds.length > 0) {
          parts.push(`${targetThreadIds.length} chat${targetThreadIds.length > 1 ? 's' : ''}`);
        }
        if (postToStory) parts.push('Your Story');
        showToast(`Sent to ${parts.join(' & ')}`);
      } catch (err) {
        handleFirestoreError(err, OperationType.WRITE, 'stories/snaps');
      }
    },
    [ownProfile, threads, friendships, showToast]
  );

  const openSnap = useCallback(
    (message: ChatMessage, isReplay = false) => {
      if (!uid || !message.snap) return;
      const opened = message.snap.openedByIds.includes(uid);
      const replayed = message.snap.replayedByIds.includes(uid);
      if (!isReplay && opened) {
        showToast('Already opened — tap Replay to view once more');
        return;
      }
      if (isReplay && replayed) {
        showToast('Replay already used');
        return;
      }
      setActiveSnapView({ message, isReplay });
    },
    [uid, showToast]
  );

  const closeActiveSnap = useCallback(async () => {
    if (!uid || !activeSnapView) {
      setActiveSnapView(null);
      return;
    }
    const { message, isReplay } = activeSnapView;
    const snap = message.snap;
    setActiveSnapView(null);
    if (!snap) return;
    const openedByIds = Array.from(new Set([...snap.openedByIds, uid]));
    const replayedByIds = isReplay
      ? Array.from(new Set([...snap.replayedByIds, uid]))
      : snap.replayedByIds;
    try {
      await updateDoc(doc(db, 'threads', message.threadId, 'messages', message.id), {
        snap: { ...snap, openedByIds, replayedByIds },
      });
    } catch (err) {
      handleFirestoreError(
        err,
        OperationType.UPDATE,
        `threads/${message.threadId}/messages/${message.id}`
      );
    }
  }, [uid, activeSnapView]);

  // --- Stories ---
  const openStoryForUser = useCallback((userId: string) => setActiveStoryAuthorId(userId), []);
  const closeStoryViewer = useCallback(() => setActiveStoryAuthorId(null), []);

  const markStoryViewed = useCallback(
    async (storyId: string) => {
      if (!uid) return;
      const target = stories.find((s) => s.id === storyId);
      if (!target || target.viewedByIds.includes(uid)) return;
      try {
        await updateDoc(doc(db, 'stories', storyId), {
          viewedByIds: Array.from(new Set([...target.viewedByIds, uid])).slice(0, 100),
        });
      } catch (err) {
        handleFirestoreError(err, OperationType.UPDATE, `stories/${storyId}`);
      }
    },
    [uid, stories]
  );

  const replyToStory = useCallback(
    async (authorUserId: string, captionRef: string, replyText: string) => {
      if (!ownProfile) return;
      const clean = replyText.trim().slice(0, 1000);
      if (!clean) return;
      const other = users.find((u) => u.id === authorUserId);
      if (!other) return;
      const existingThread = threads.find(
        (t) =>
          !t.isGroup &&
          t.memberIds.includes(ownProfile.id) &&
          t.memberIds.includes(authorUserId)
      );
      const threadId = existingThread?.id ?? shortId('t');
      const msgId = shortId('sr');
      const now = Date.now();
      try {
        if (!existingThread) {
          await setDoc(doc(db, 'threads', threadId), {
            id: threadId,
            isGroup: false,
            title: other.name,
            memberIds: [ownProfile.id, other.id],
            adminId: null,
            groupEmoji: '👋',
            lastMessagePreview: clean.slice(0, 180),
            lastMessageTime: now,
            unreadByUser: { [ownProfile.id]: 0, [other.id]: 1 },
            createdAt: serverTimestamp(),
            updatedAt: serverTimestamp(),
          });
        } else {
          await updateDoc(doc(db, 'threads', threadId), {
            lastMessagePreview: clean.slice(0, 180),
            lastMessageTime: now,
            unreadByUser: {
              ...existingThread.unreadByUser,
              [ownProfile.id]: 0,
              [other.id]: (existingThread.unreadByUser[other.id] ?? 0) + 1,
            },
            updatedAt: serverTimestamp(),
          });
        }
        await setDoc(doc(db, 'threads', threadId, 'messages', msgId), {
          id: msgId,
          threadId,
          senderId: ownProfile.id,
          senderName: ownProfile.name,
          type: MessageType.TEXT,
          text: clean,
          timestamp: now,
          isSaved: false,
          replyToId: null,
          replyPreview: `Story: ${captionRef.trim() || 'Photo'}`.slice(0, 160),
          replySenderName: other.name.slice(0, 40),
          reactions: {},
          snap: null,
          stickerMood: null,
          createdAt: serverTimestamp(),
        });
        showToast(`Replied to ${other.name.split(' ')[0]}'s story`);
      } catch (err) {
        handleFirestoreError(err, OperationType.WRITE, `threads/${threadId}/messages/${msgId}`);
      }
    },
    [ownProfile, users, threads, showToast]
  );

  // --- Groups ---
  const openCreateGroupModal = useCallback(() => {
    setEditingGroupThreadId(null);
    setShowGroupModal(true);
  }, []);
  const openEditGroupModal = useCallback((threadId: string) => {
    setEditingGroupThreadId(threadId);
    setShowGroupModal(true);
  }, []);
  const closeGroupModal = useCallback(() => {
    setShowGroupModal(false);
    setEditingGroupThreadId(null);
  }, []);

  const saveGroup = useCallback(
    async (title: string, emoji: string, memberIds: string[]) => {
      if (!ownProfile) return;
      const cleanTitle = (title.trim() || 'New Group').slice(0, 64);
      const finalMembers = Array.from(new Set([...memberIds, ownProfile.id])).slice(0, 50);
      try {
        if (!editingGroupThreadId) {
          const newId = shortId('t_grp', 6);
          const sysId = shortId('sys', 6);
          const now = Date.now();
          await setDoc(doc(db, 'threads', newId), {
            id: newId,
            isGroup: true,
            title: cleanTitle,
            memberIds: finalMembers,
            adminId: ownProfile.id,
            groupEmoji: emoji,
            lastMessagePreview: 'Group created',
            lastMessageTime: now,
            unreadByUser: {},
            createdAt: serverTimestamp(),
            updatedAt: serverTimestamp(),
          });
          await setDoc(doc(db, 'threads', newId, 'messages', sysId), {
            id: sysId,
            threadId: newId,
            senderId: ownProfile.id,
            senderName: ownProfile.name,
            type: MessageType.SYSTEM,
            text: `${ownProfile.name.split(' ')[0]} created ${cleanTitle}`,
            timestamp: now,
            isSaved: false,
            replyToId: null,
            replyPreview: null,
            replySenderName: null,
            reactions: {},
            snap: null,
            stickerMood: null,
            createdAt: serverTimestamp(),
          });
          setShowGroupModal(false);
          setEditingGroupThreadId(null);
          setSelectedThreadId(newId);
          setActiveTab(AppTab.CHATS);
          setMobileChatOpen(true);
          showToast(`Created ${cleanTitle}`);
        } else {
          await updateDoc(doc(db, 'threads', editingGroupThreadId), {
            title: cleanTitle,
            groupEmoji: emoji,
            memberIds: finalMembers,
            updatedAt: serverTimestamp(),
          });
          setShowGroupModal(false);
          setEditingGroupThreadId(null);
          showToast(`Updated ${cleanTitle}`);
        }
      } catch (err) {
        handleFirestoreError(err, OperationType.WRITE, 'threads');
      }
    },
    [ownProfile, editingGroupThreadId, showToast]
  );

  // Unused helper kept out of public API; check counts
  const fetchSavedMessagesCount = useCallback(async (): Promise<number> => {
    if (!effectiveThreadId) return 0;
    try {
      const snap = await getDocs(
        query(
          collection(db, 'threads', effectiveThreadId, 'messages'),
          where('isSaved', '==', true),
          limit(50)
        )
      );
      return snap.size;
    } catch {
      return 0;
    }
  }, [effectiveThreadId]);
  void fetchSavedMessagesCount;

  return {
    authReady,
    firebaseUser,
    emailVerified,
    pendingHandle,
    profileLoaded,
    authBusy,
    data,
    currentUser,
    authError,
    activeTab,
    selectedThreadId: effectiveThreadId,
    mobileChatOpen,
    showRightDrawer,
    showAvatarEditor,
    viewingProfileUserId,
    searchQuery,
    replyingTo,
    pendingMedia,
    activeSnapView,
    activeStoryAuthorId,
    showGroupModal,
    editingGroupThreadId,
    toastMessage,
    clearAuthError,
    signInWithGoogle,
    signUpWithEmail,
    signInWithEmail,
    resendVerificationEmail,
    refreshVerificationStatus,
    completeProfileSetup,
    signOut,
    deleteActiveAccount,
    updateProfile,
    openAvatarEditor,
    closeAvatarEditor,
    openUserProfile,
    closeUserProfile,
    selectTab,
    setSearchQuery,
    toggleRightDrawer,
    openThread,
    closeMobileChat,
    setReplyingTo,
    sendFriendRequest,
    sendFriendRequestByUsername,
    acceptFriendRequest,
    removeFriend,
    startChatWithFriend,
    sendTextMessage,
    sendSticker,
    toggleSaveMessage,
    toggleReaction,
    capturePendingMedia,
    clearPendingMedia,
    sendSnap,
    openSnap,
    closeActiveSnap,
    openStoryForUser,
    closeStoryViewer,
    markStoryViewed,
    replyToStory,
    openCreateGroupModal,
    openEditGroupModal,
    closeGroupModal,
    saveGroup,
    saveAvatar,
  };
}
