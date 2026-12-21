import React, { useEffect, useState } from 'react';

export default function MealPhoto({meal}) {
  const [src, setSrc] = useState('');
  useEffect(() => {
    const url = meal?.imageUrl;
    setSrc('');
    if (!/^\/api\/meals\/images\/[a-f0-9-]{36}$/.test(url || '')) return;
    const controller = new AbortController();
    let objectUrl;
    fetch(url, {
      headers: { Authorization: 'Bearer ' + localStorage.getItem('token') },
      signal: controller.signal
    }).then(res => res.ok ? res.blob() : null).then(blob => {
      if (blob && !controller.signal.aborted) {
        objectUrl = URL.createObjectURL(blob);
        setSrc(objectUrl);
      }
    }).catch(() => setSrc(''));
    return () => {
      controller.abort();
      if (objectUrl) URL.revokeObjectURL(objectUrl);
    };
  }, [meal?.imageUrl]);
  return src ? <img className="meal-photo" alt={meal.title} src={src} /> : null;
}
