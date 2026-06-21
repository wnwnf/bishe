import { ref, onUnmounted } from 'vue';
import { gsap } from 'gsap';

export function useRuntimeAnimation() {
  const animations = ref(new Map());
  const timeline = ref(null);

  // 创建设备状态动画
  const animateDeviceStatus = (deviceId, status, progress) => {
    const element = document.querySelector(`[data-device-id="${deviceId}"]`);
    if (!element) return;

    // 先清理之前的动画
    if (animations.value.has(deviceId)) {
      animations.value.get(deviceId).kill();
    }

    let animation;
    switch (status) {
      case 'processing':
        // 处理中动画 - 闪烁效果
        animation = gsap.to(element, {
          backgroundColor: '#4CAF50',
          scale: 1.05,
          duration: 0.3,
          repeat: -1,
          yoyo: true
        });
        break;
      case 'idle':
        // 待机状态
        animation = gsap.to(element, {
          backgroundColor: '#9E9E9E',
          scale: 1,
          duration: 0.3
        });
        break;
      case 'completed':
        // 完成状态
        animation = gsap.to(element, {
          backgroundColor: '#2196F3',
          scale: 1,
          duration: 0.3
        });
        break;
      case 'error':
        // 错误状态
        animation = gsap.to(element, {
          backgroundColor: '#F44336',
          scale: 1.1,
          duration: 0.2,
          repeat: 3,
          yoyo: true
        });
        break;
    }

    if (animation) {
      animations.value.set(deviceId, animation);
    }
  };

  // 创建AGV移动动画
  const animateAGVMove = (agvId, startPos, endPos, duration = 1) => {
    const element = document.querySelector(`[data-agv-id="${agvId}"]`);
    if (!element) return;

    const animation = gsap.to(element, {
      x: endPos.x - startPos.x,
      y: endPos.y - startPos.y,
      duration: duration,
      ease: 'power1.inOut'
    });

    return animation;
  };

  // 创建物料流动动画
  const animateMaterialFlow = (materialId, path, onComplete) => {
    const element = document.querySelector(`[data-material-id="${materialId}"]`);
    if (!element) return;

    if (path.length < 2) return;

    const tl = gsap.timeline({ onComplete });

    for (let i = 1; i < path.length; i++) {
      tl.to(element, {
        x: path[i].x - path[i - 1].x,
        y: path[i].y - path[i - 1].y,
        duration: 0.5,
        ease: 'power1.inOut'
      });
    }

    return tl;
  };

  // 创建进度条动画
  const animateProgress = (element, progress, duration = 0.3) => {
    gsap.to(element, {
      width: `${progress}%`,
      duration: duration,
      ease: 'power1.out'
    });
  };

  // 暂停所有动画
  const pauseAll = () => {
    animations.value.forEach(anim => anim.pause());
    if (timeline.value) {
      timeline.value.pause();
    }
  };

  // 恢复所有动画
  const resumeAll = () => {
    animations.value.forEach(anim => anim.resume());
    if (timeline.value) {
      timeline.value.resume();
    }
  };

  // 清理所有动画
  const clearAll = () => {
    animations.value.forEach(anim => anim.kill());
    animations.value.clear();
    if (timeline.value) {
      timeline.value.kill();
      timeline.value = null;
    }
    gsap.globalTimeline.clear();
  };

  onUnmounted(() => {
    clearAll();
  });

  return {
    animations,
    timeline,
    animateDeviceStatus,
    animateAGVMove,
    animateMaterialFlow,
    animateProgress,
    pauseAll,
    resumeAll,
    clearAll
  };
}
