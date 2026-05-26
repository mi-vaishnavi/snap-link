document.addEventListener('DOMContentLoaded', () => {
    // Copy button handling
    const copyButtons = document.querySelectorAll('.copy-btn');
    copyButtons.forEach(button => {
        button.addEventListener('click', async () => {
            const url = button.getAttribute('data-url');
            try {
                await navigator.clipboard.writeText(url);
                
                // Visual feedback
                const originalContent = button.innerHTML;
                button.innerHTML = '✓';
                button.style.color = '#34d399';
                button.style.borderColor = 'rgba(52, 211, 153, 0.3)';
                
                setTimeout(() => {
                    button.innerHTML = originalContent;
                    button.style.color = '';
                    button.style.borderColor = '';
                }, 2000);
            } catch (err) {
                console.error('Failed to copy text: ', err);
            }
        });
    });

    // Shortener form submission logic
    const shortenerForm = document.getElementById('shortener-form');
    if (shortenerForm) {
        shortenerForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            
            const submitBtn = shortenerForm.querySelector('button[type="submit"]');
            const originalBtnText = submitBtn.innerHTML;
            
            // Show loading state
            submitBtn.disabled = true;
            submitBtn.innerHTML = 'Shortening...';
            
            const originalUrl = document.getElementById('originalUrl').value;
            const customAlias = document.getElementById('customAlias').value;
            const expiresVal = document.getElementById('expiresInDays').value;
            const expiresInDays = expiresVal ? parseInt(expiresVal) : null;

            const errorContainer = document.getElementById('form-error-container');
            errorContainer.style.display = 'none';

            // Get CSRF Token
            const csrfToken = document.querySelector('input[name="_csrf"]')?.value;

            try {
                const response = await fetch('/api/urls', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'X-CSRF-TOKEN': csrfToken
                    },
                    body: JSON.stringify({
                        originalUrl,
                        customAlias,
                        expiresInDays
                    })
                });

                if (response.ok) {
                    // Success -> Refresh the page to show new URL
                    window.location.reload();
                } else {
                    const errorData = await response.json();
                    errorContainer.innerText = errorData.message || 'An error occurred. Please try again.';
                    errorContainer.style.display = 'block';
                }
            } catch (err) {
                errorContainer.innerText = 'Network error. Please check database connectivity.';
                errorContainer.style.display = 'block';
            } finally {
                submitBtn.disabled = false;
                submitBtn.innerHTML = originalBtnText;
            }
        });
    }

    // Delete handling
    const deleteButtons = document.querySelectorAll('.delete-btn');
    deleteButtons.forEach(button => {
        button.addEventListener('click', async () => {
            if (!confirm('Are you sure you want to delete this short link?')) {
                return;
            }

            const code = button.getAttribute('data-code');
            const csrfToken = document.querySelector('input[name="_csrf"]')?.value;

            try {
                const response = await fetch(`/api/urls/${code}`, {
                    method: 'DELETE',
                    headers: {
                        'X-CSRF-TOKEN': csrfToken
                    }
                });

                if (response.ok) {
                    // Success -> Remove row from UI or reload
                    window.location.reload();
                } else {
                    alert('Failed to delete link.');
                }
            } catch (err) {
                alert('Network error. Failed to delete.');
            }
        });
    });
});
