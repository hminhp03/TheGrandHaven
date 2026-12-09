(function () {
  'use strict';

  const documents = {
    faqs: {
      title: 'FAQs',
      body: '<h3>What is included in the villa rate?</h3><p>Villa rates include daily breakfast, Wi-Fi, non-motorised water activities and personalised host service. Airport transfers and selected spa treatments may be booked separately.</p><h3>What are the check-in and check-out times?</h3><p>Check-in begins at 3:00 PM and check-out is by 12:00 PM. Early arrival or late departure is subject to availability.</p><h3>Do you welcome families?</h3><p>Yes. Selected villas and retreat programmes are suitable for families travelling with children, with age-appropriate dining options available.</p><h3>How do guests reach the resort?</h3><p>The retreat is reached by private transfer. Detailed arrival instructions are shared with confirmed guests.</p><h3>What is the cancellation policy?</h3><p>The applicable deposit, cancellation deadline and fees are shown clearly before a reservation is confirmed.</p><h3>Is Wi-Fi available?</h3><p>Complimentary high-speed Wi-Fi is available in villas and public areas. Some spaces are maintained as quiet, device-free zones.</p>'
    },
    privacy: {
      title: 'Privacy Policy',
      body: '<p><em>Last updated: 1 October 2026</em></p><p>At The Grand Haven, we are committed to protecting your personal information and your right to privacy. This policy describes how we collect, use, and safeguard your data.</p><h3>1. Information We Collect</h3><p>We may collect the following categories of personal data:</p><ul><li>Identity data: name, date of birth, passport/ID number</li><li>Contact data: email address, telephone number, mailing address</li><li>Reservation data: stay dates, villa preferences, dietary requirements, health and wellness information you voluntarily provide</li><li>Financial data: payment card details (stored securely via PCI-DSS compliant processors)</li><li>Usage data: IP address, browser type, pages visited on our website</li></ul><h3>2. How We Use Your Information</h3><p>We use your personal data to process reservations, personalise your stay, communicate important arrival information, and improve our services. We do not sell your personal data to third parties.</p><h3>3. Data Retention</h3><p>We retain your personal data for as long as necessary to fulfil the purposes outlined in this policy, or as required by applicable law. Guest profile data is retained for up to 5 years after your last stay.</p><h3>4. Your Rights</h3><p>Depending on your jurisdiction, you may have the right to access, correct, or delete your personal data. To exercise your rights, please contact us at privacy@thegrandhaven.com.</p><h3>5. Security</h3><p>We implement industry-standard technical and organisational measures to protect your data, including encryption of sensitive health and financial information at rest and in transit.</p><h3>6. Contact</h3><p>For any privacy-related enquiries, please write to our Data Privacy Officer at privacy@thegrandhaven.com.</p>'
    },
    terms: {
      title: 'Terms of Stay',
      body: '<p><em>Effective from 1 January 2026</em></p><p>These Terms of Stay set out the conditions that apply when you reserve or visit The Grand Haven. They are designed to protect the comfort, safety and privacy of every guest.</p><h3>1. Reservations and Payment</h3><p>Rates, inclusions, deposits and the payment timetable are shown before you confirm a reservation. A booking is confirmed only when the required deposit has been received and we issue a written confirmation.</p><h3>2. Changes and Cancellations</h3><p>Any cancellation, amendment or no-show condition shown during booking forms part of your reservation. We recommend travel insurance to protect against changes caused by events outside your control.</p><h3>3. Arrival and Departure</h3><p>Check-in begins at 3:00 PM and check-out is by 12:00 PM. Requests for early arrival or late departure are subject to availability and may involve an additional charge.</p><h3>4. Guest Information and Conduct</h3><p>Only registered guests may occupy a villa. Guests must provide accurate reservation information and respect fellow guests, colleagues, the property and the surrounding natural environment.</p><h3>5. Care of the Property</h3><p>Guests are responsible for loss or damage caused by themselves or their visitors. We will explain any incidental authorisation, investigation and release process transparently at check-in.</p><h3>6. Health, Safety and Assistance</h3><p>Please tell us in advance about accessibility, dietary or wellness needs that may help us prepare for your stay. In an emergency, our team will act to protect guests and comply with applicable law.</p><h3>7. Contact</h3><p>For questions about a reservation or these terms, please contact stay@thegrandhaven.com before your arrival.</p>'
    },
    cookies: {
      title: 'Cookie Preferences',
      body: '<p>Cookies help this website operate securely and remember useful preferences. You can manage non-essential cookies in your browser settings.</p><h3>Essential Cookies</h3><p>These support secure login, session management and reservations. They are necessary for the website to work and cannot be disabled.</p><h3>Performance Cookies</h3><p>These help us understand anonymous website usage and improve performance. They do not directly identify you.</p><h3>Functional Cookies</h3><p>These remember choices such as language, accessibility preferences and previous searches for a more convenient visit.</p><h3>Marketing Cookies</h3><p>These support relevant communications and are used only with your consent.</p>'
    },
    accessibility: {
      title: 'Accessibility',
      body: '<p>The Grand Haven aims to make its website and retreat welcoming to guests of all abilities.</p><h3>Digital Accessibility</h3><p>We work toward WCAG 2.1 Level AA, including keyboard navigation, visible focus states, meaningful alternative text and sufficient colour contrast.</p><h3>At the Resort</h3><p>Accessible accommodation, dining support and arrival assistance may be arranged in advance, subject to availability. Please share your needs while booking so our team can prepare for your stay.</p><h3>Feedback and Assistance</h3><p>Please contact access@thegrandhaven.com with an accessibility request or to report a barrier. We welcome feedback and will respond as promptly as possible.</p>'
    }
  };

  const overlay = document.getElementById('siteLegalOverlay');
  if (!overlay) return;
  const title = document.getElementById('siteLegalTitle');
  const body = document.getElementById('siteLegalBody');
  const closeButtons = overlay.querySelectorAll('.site-legal-close, .site-legal-done');
  let previousFocus = null;

  function closeDialog() {
    overlay.hidden = true;
    document.body.classList.remove('legal-dialog-open');
    if (previousFocus) previousFocus.focus();
  }

  document.querySelectorAll('[data-legal-document]').forEach(function (button) {
    button.addEventListener('click', function () {
      const content = documents[button.dataset.legalDocument];
      if (!content) return;
      previousFocus = button;
      title.textContent = content.title;
      body.innerHTML = content.body;
      // Dịch ngay (không chờ observer) để hộp thoại không nháy tiếng Anh; i18n-legal.js giữ bản tiếng Việt
      if (window.GH_I18N && window.GH_I18N.translate) { window.GH_I18N.translate(title); window.GH_I18N.translate(body); }
      overlay.hidden = false;
      document.body.classList.add('legal-dialog-open');
      overlay.querySelector('.site-legal-close').focus();
    });
  });
  closeButtons.forEach(function (button) { button.addEventListener('click', closeDialog); });
  overlay.addEventListener('click', function (event) { if (event.target === overlay) closeDialog(); });
  document.addEventListener('keydown', function (event) {
    if (event.key === 'Escape' && !overlay.hidden) closeDialog();
  });
}());
