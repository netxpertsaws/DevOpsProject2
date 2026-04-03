// NetXperts DevOps LMS - Main JavaScript

document.addEventListener('DOMContentLoaded', function() {
    initTabs();
    initProgressTracking();
    initAlertDismiss();
    initConfirmDialogs();
});

// Tab functionality
function initTabs() {
    const tabBtns = document.querySelectorAll('.tab-btn');
    const tabContents = document.querySelectorAll('.tab-content');

    tabBtns.forEach(btn => {
        btn.addEventListener('click', function() {
            const targetId = this.dataset.tab;

            // Remove active class from all buttons and contents
            tabBtns.forEach(b => b.classList.remove('active'));
            tabContents.forEach(c => c.classList.remove('active'));

            // Add active class to clicked button and corresponding content
            this.classList.add('active');
            document.getElementById(targetId).classList.add('active');
        });
    });
}

// Progress tracking
function initProgressTracking() {
    // Mark video as watched
    const videoWatchedBtns = document.querySelectorAll('.mark-video-watched');
    videoWatchedBtns.forEach(btn => {
        btn.addEventListener('click', function() {
            const projectId = this.dataset.projectId;
            updateProgress('video', projectId, this);
        });
    });

    // Mark PPT as viewed
    const pptViewedBtns = document.querySelectorAll('.mark-ppt-viewed');
    pptViewedBtns.forEach(btn => {
        btn.addEventListener('click', function() {
            const projectId = this.dataset.projectId;
            updateProgress('ppt', projectId, this);
        });
    });

    // Mark notes as read
    const notesReadBtns = document.querySelectorAll('.mark-notes-read');
    notesReadBtns.forEach(btn => {
        btn.addEventListener('click', function() {
            const projectId = this.dataset.projectId;
            updateProgress('notes', projectId, this);
        });
    });

    // Mark assignment as completed
    const assignmentCompletedBtns = document.querySelectorAll('.mark-assignment-completed');
    assignmentCompletedBtns.forEach(btn => {
        btn.addEventListener('click', function() {
            const projectId = this.dataset.projectId;
            updateProgress('assignment', projectId, this);
        });
    });
}

function updateProgress(type, projectId, button) {
    fetch(`/student/progress/${type}/${projectId}`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        }
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            // Update button appearance
            button.classList.add('btn-success');
            button.classList.remove('btn-secondary');
            button.innerHTML = '✓ Completed';
            button.disabled = true;

            // Update progress bar if exists
            const progressFill = document.querySelector('.progress-fill');
            if (progressFill && data.progress !== undefined) {
                progressFill.style.width = data.progress + '%';
                const progressText = document.querySelector('.progress-text');
                if (progressText) {
                    progressText.textContent = data.progress + '%';
                }
                
                // Check if course is complete
                if (data.progress === 100) {
                    showNotification('Congratulations! You have completed this course. Your certificate is now available!', 'success');
                    setTimeout(() => {
                        location.reload();
                    }, 2000);
                }
            }

            showNotification('Progress updated!', 'success');
        }
    })
    .catch(error => {
        console.error('Error:', error);
        showNotification('Failed to update progress. Please try again.', 'error');
    });
}

// Alert dismiss functionality
function initAlertDismiss() {
    const alerts = document.querySelectorAll('.alert');
    alerts.forEach(alert => {
        setTimeout(() => {
            alert.style.opacity = '0';
            setTimeout(() => alert.remove(), 300);
        }, 5000);
    });
}

// Confirm dialogs
function initConfirmDialogs() {
    const confirmBtns = document.querySelectorAll('[data-confirm]');
    confirmBtns.forEach(btn => {
        btn.addEventListener('click', function(e) {
            const message = this.dataset.confirm || 'Are you sure?';
            if (!confirm(message)) {
                e.preventDefault();
            }
        });
    });
}

// Notification function
function showNotification(message, type = 'info') {
    const notification = document.createElement('div');
    notification.className = `alert alert-${type}`;
    notification.innerHTML = `
        <span>${message}</span>
    `;
    
    document.body.appendChild(notification);
    
    // Position the notification
    notification.style.position = 'fixed';
    notification.style.top = '20px';
    notification.style.right = '20px';
    notification.style.zIndex = '9999';
    notification.style.animation = 'slideIn 0.3s ease';
    
    setTimeout(() => {
        notification.style.opacity = '0';
        setTimeout(() => notification.remove(), 300);
    }, 3000);
}

// Form validation
function validateForm(formId) {
    const form = document.getElementById(formId);
    if (!form) return true;

    const requiredFields = form.querySelectorAll('[required]');
    let isValid = true;

    requiredFields.forEach(field => {
        if (!field.value.trim()) {
            field.classList.add('error');
            isValid = false;
        } else {
            field.classList.remove('error');
        }
    });

    return isValid;
}

// Password confirmation
function validatePassword() {
    const password = document.getElementById('password');
    const confirmPassword = document.getElementById('confirmPassword');
    
    if (password && confirmPassword) {
        if (password.value !== confirmPassword.value) {
            confirmPassword.setCustomValidity('Passwords do not match');
            return false;
        } else {
            confirmPassword.setCustomValidity('');
            return true;
        }
    }
    return true;
}

// Video embed helper
function getEmbedUrl(url) {
    if (!url) return '';
    
    // Google Drive video
    if (url.includes('drive.google.com')) {
        const fileId = extractDriveId(url);
        return `https://drive.google.com/file/d/${fileId}/preview`;
    }
    
    // YouTube
    if (url.includes('youtube.com') || url.includes('youtu.be')) {
        const videoId = extractYouTubeId(url);
        return `https://www.youtube.com/embed/${videoId}`;
    }
    
    return url;
}

function extractDriveId(url) {
    const match = url.match(/\/d\/([a-zA-Z0-9_-]+)/);
    if (match) return match[1];
    
    const idMatch = url.match(/id=([a-zA-Z0-9_-]+)/);
    if (idMatch) return idMatch[1];
    
    return url;
}

function extractYouTubeId(url) {
    const match = url.match(/(?:youtube\.com\/watch\?v=|youtu\.be\/)([a-zA-Z0-9_-]+)/);
    return match ? match[1] : url;
}

// Contact form submission
function submitContactForm(event) {
    event.preventDefault();
    const form = event.target;
    const formData = new FormData(form);
    
    fetch(form.action, {
        method: 'POST',
        body: formData
    })
    .then(response => {
        if (response.ok) {
            showNotification('Message sent successfully!', 'success');
            form.reset();
        } else {
            throw new Error('Failed to send message');
        }
    })
    .catch(error => {
        showNotification('Failed to send message. Please try again.', 'error');
    });
}

// Sidebar toggle for mobile
function toggleSidebar() {
    const sidebar = document.querySelector('.sidebar');
    if (sidebar) {
        sidebar.classList.toggle('active');
    }
}

// Print certificate
function printCertificate() {
    window.print();
}

// Animation keyframes
const style = document.createElement('style');
style.textContent = `
    @keyframes slideIn {
        from {
            transform: translateX(100%);
            opacity: 0;
        }
        to {
            transform: translateX(0);
            opacity: 1;
        }
    }
`;
document.head.appendChild(style);
