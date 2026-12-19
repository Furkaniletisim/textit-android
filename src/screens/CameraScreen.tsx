import React, { useEffect, useRef, useState } from 'react';
import {
  Camera,
  RefreshCw,
  Upload,
  X,
} from 'lucide-react';
import { CAMERA_SCENES } from '../lib/avatarPresets';
import { compressImageDataUrl } from '../lib/imageCompress';
import { snapGradientCss, snapResUrl } from '../types/models';
import { useI18n } from '../i18n/LanguageContext';

interface CameraScreenProps {
  onMediaCaptured: (sourceResKey: string | null, sourceUri: string | null) => void;
  onClose: () => void;
}

export const CameraScreen: React.FC<CameraScreenProps> = ({
  onMediaCaptured,
  onClose,
}) => {
  const { t } = useI18n();
  const videoRef = useRef<HTMLVideoElement | null>(null);
  const streamRef = useRef<MediaStream | null>(null);
  const fileInputRef = useRef<HTMLInputElement | null>(null);

  const [cameraActive, setCameraActive] = useState(false);
  const [cameraError, setCameraError] = useState<string | null>(null);
  const [facingMode, setFacingMode] = useState<'user' | 'environment'>('user');
  const [selectedSceneKey, setSelectedSceneKey] = useState<string>(CAMERA_SCENES[0].key);

  const stopStream = () => {
    if (streamRef.current) {
      streamRef.current.getTracks().forEach((t) => t.stop());
      streamRef.current = null;
    }
    setCameraActive(false);
  };

  const startCamera = async (mode: 'user' | 'environment') => {
    stopStream();
    setCameraError(null);
    if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
      setCameraError(t('cam.unavailable'));
      return;
    }
    try {
      const stream = await navigator.mediaDevices.getUserMedia({
        video: { facingMode: mode },
        audio: false,
      });
      streamRef.current = stream;
      if (videoRef.current) {
        videoRef.current.srcObject = stream;
      }
      setCameraActive(true);
    } catch {
      setCameraError(t('cam.unavailable'));
      setCameraActive(false);
    }
  };

  useEffect(() => {
    return () => stopStream();
  }, []);

  const handleFlip = () => {
    const next = facingMode === 'user' ? 'environment' : 'user';
    setFacingMode(next);
    if (cameraActive) {
      void startCamera(next);
    }
  };

  const handleShutter = () => {
    if (cameraActive && videoRef.current && videoRef.current.videoWidth > 0) {
      const video = videoRef.current;
      const canvas = document.createElement('canvas');
      const maxDim = 480;
      const ratio = Math.min(1, maxDim / Math.max(video.videoWidth, video.videoHeight));
      canvas.width = Math.round(video.videoWidth * ratio);
      canvas.height = Math.round(video.videoHeight * ratio);
      const ctx = canvas.getContext('2d');
      if (ctx) {
        if (facingMode === 'user') {
          ctx.translate(canvas.width, 0);
          ctx.scale(-1, 1);
        }
        ctx.drawImage(video, 0, 0, canvas.width, canvas.height);
        const rawUrl = canvas.toDataURL('image/jpeg', 0.65);
        stopStream();
        void compressImageDataUrl(rawUrl).then((compressed) => {
          onMediaCaptured(null, compressed || null);
        });
        return;
      }
    }
    stopStream();
    onMediaCaptured(selectedSceneKey, null);
  };

  const handleUpload = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      if (typeof reader.result === 'string') {
        const raw = reader.result;
        stopStream();
        void compressImageDataUrl(raw).then((compressed) => {
          if (compressed) onMediaCaptured(null, compressed);
        });
      }
    };
    reader.readAsDataURL(file);
  };

  const selectedScene = CAMERA_SCENES.find((s) => s.key === selectedSceneKey) ?? CAMERA_SCENES[0];
  const sceneUrl = snapResUrl(selectedScene.key);

  return (
    <div className="h-full w-full bg-matte-black relative overflow-hidden flex flex-col">
      {/* Live Video or Demo Scene */}
      <div className="absolute inset-0">
        <video
          ref={videoRef}
          autoPlay
          playsInline
          muted
          className={`w-full h-full object-cover ${cameraActive ? 'block' : 'hidden'} ${
            facingMode === 'user' ? '-scale-x-100' : ''
          }`}
        />
        {!cameraActive &&
          (sceneUrl ? (
            <img
              src={sceneUrl}
              alt={selectedScene.label}
              className="w-full h-full object-cover"
            />
          ) : (
            <div
              className="w-full h-full"
              style={{ background: snapGradientCss(selectedScene.key) }}
            />
          ))}
        <div className="absolute inset-0 bg-gradient-to-b from-black/45 via-transparent to-black/75 pointer-events-none" />
      </div>

      {/* Top controls */}
      <div className="relative z-10 px-4 pt-4 flex items-center justify-between">
        <button
          onClick={() => {
            stopStream();
            onClose();
          }}
          aria-label="Close camera"
          className="w-10 h-10 rounded-full bg-black/45 backdrop-blur-md border border-white/15 flex items-center justify-center text-white hover:bg-black/65 transition-colors"
        >
          <X className="w-5 h-5" />
        </button>

        <div className="flex items-center gap-2">
          {!cameraActive && (
            <button
              onClick={() => void startCamera(facingMode)}
              className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full bg-black/55 backdrop-blur-md border border-white/20 text-[12px] font-semibold text-white hover:bg-black/75 transition-colors"
            >
              <Camera className="w-3.5 h-3.5 text-cyber-blue" />
              {t('cam.enable')}
            </button>
          )}
          <button
            onClick={handleFlip}
            aria-label="Flip camera"
            className="w-10 h-10 rounded-full bg-black/45 backdrop-blur-md border border-white/15 flex items-center justify-center text-white hover:bg-black/65 transition-colors"
          >
            <RefreshCw className="w-4 h-4" />
          </button>
        </div>
      </div>

      {/* Status note when live camera isn't active */}
      {!cameraActive && (
        <div className="relative z-10 mt-3 flex justify-center">
          <span className="bg-black/50 backdrop-blur-md border border-white/15 rounded-full px-3 py-1 text-[11.5px] font-medium text-white/90">
            {cameraError ?? t('cam.demoActive')}
          </span>
        </div>
      )}

      <div className="flex-1" />

      {/* Scene selector */}
      {!cameraActive && (
        <div className="relative z-10 px-4 mb-5 flex justify-center gap-2 overflow-x-auto no-scrollbar">
          {CAMERA_SCENES.map((scene) => {
            const active = selectedSceneKey === scene.key;
            const thumbUrl = snapResUrl(scene.key);
            return (
              <button
                key={scene.key}
                onClick={() => setSelectedSceneKey(scene.key)}
                className={`flex flex-col items-center gap-1 shrink-0 transition-transform ${
                  active ? 'scale-105' : 'opacity-75 hover:opacity-100'
                }`}
              >
                <div
                  className={`w-12 h-12 rounded-[14px] overflow-hidden border-2 ${
                    active ? 'border-cyber-blue' : 'border-white/25'
                  }`}
                >
                  {thumbUrl ? (
                    <img
                      src={thumbUrl}
                      alt={scene.label}
                      className="w-full h-full object-cover"
                    />
                  ) : (
                    <div
                      className="w-full h-full"
                      style={{ background: snapGradientCss(scene.key) }}
                    />
                  )}
                </div>
                <span className="text-[11px] font-semibold text-white drop-shadow">
                  {scene.label}
                </span>
              </button>
            );
          })}
        </div>
      )}

      {/* Bottom shutter row */}
      <div className="relative z-10 px-6 pb-8 flex items-center justify-center gap-10">
        <button
          onClick={() => fileInputRef.current?.click()}
          title="Upload photo"
          className="w-12 h-12 rounded-full bg-black/50 backdrop-blur-md border border-white/20 flex items-center justify-center text-white hover:bg-black/70 transition-colors"
        >
          <Upload className="w-5 h-5" />
        </button>
        <input
          ref={fileInputRef}
          type="file"
          accept="image/*"
          onChange={handleUpload}
          className="hidden"
        />

        <button
          onClick={handleShutter}
          aria-label="Take snap"
          className="w-20 h-20 rounded-full border-[5px] border-white bg-white/15 backdrop-blur-sm flex items-center justify-center active:scale-95 transition-transform shadow-2xl"
        >
          <span className="w-14 h-14 rounded-full bg-white/95" />
        </button>

        <div className="w-12 h-12" />
      </div>
    </div>
  );
};
