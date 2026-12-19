const MAX_DATA_URL_CHARS = 240_000;

/**
 * Resizes and compresses a data URL image so it stays comfortably under
 * Firestore document size bounds while remaining crisp on mobile and desktop.
 */
export function compressImageDataUrl(
  inputDataUrl: string,
  maxDim = 480,
  initialQuality = 0.62
): Promise<string> {
  return new Promise((resolve) => {
    const img = new Image();
    img.onload = () => {
      const ratio = Math.min(1, maxDim / Math.max(img.width, img.height));
      const w = Math.max(1, Math.round(img.width * ratio));
      const h = Math.max(1, Math.round(img.height * ratio));
      const canvas = document.createElement('canvas');
      canvas.width = w;
      canvas.height = h;
      const ctx = canvas.getContext('2d');
      if (!ctx) {
        resolve(inputDataUrl.slice(0, MAX_DATA_URL_CHARS));
        return;
      }
      ctx.drawImage(img, 0, 0, w, h);

      let quality = initialQuality;
      let out = canvas.toDataURL('image/jpeg', quality);
      while (out.length > MAX_DATA_URL_CHARS && quality > 0.25) {
        quality -= 0.1;
        out = canvas.toDataURL('image/jpeg', quality);
      }

      if (out.length > MAX_DATA_URL_CHARS) {
        const shrink = 0.72;
        canvas.width = Math.max(1, Math.round(w * shrink));
        canvas.height = Math.max(1, Math.round(h * shrink));
        ctx.drawImage(img, 0, 0, canvas.width, canvas.height);
        out = canvas.toDataURL('image/jpeg', 0.45);
      }

      resolve(out);
    };
    img.onerror = () => resolve('');
    img.src = inputDataUrl;
  });
}
