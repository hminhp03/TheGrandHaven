(function(){if(window.top!==window.self)return;function apply(){if(!document.body)return;var side=document.querySelector('.gh-staff-side,.hk-sidebar,[class^="staff-navigation-"]');if(!side)return;document.body.classList.add('staff-workspace-page');
  if (side.matches('.gh-staff-side,.hk-sidebar,[class^="staff-navigation-"]')) {
    side.classList.add('staff-sidebar-standard');
    var parts = {
      brand: '.gh-staff-brand,[class^="wordmark-"],.hk-brand',
      name: '.gh-staff-brand__name,.hk-brand-name,.text-4110,.text-3763,.text-4,.text-3272,.text-3519',
      sub: '.gh-staff-brand__sub,.hk-brand-sub,.text-4111,.text-3764,.text-5,.text-3273,.text-3520',
      label: '.gh-staff-label,.hk-workspace,[class^="workspace-"]',
      badge: '.gh-staff-badge',
      nav: '.gh-staff-nav,.hk-nav,[class^="navigation-links-"]',
      property: '.gh-staff-property,[class^="shift-context-"]',
      'property-label': '.gh-staff-property__label,.text-4126,.text-3781,.text-22,.text-3290,.text-3537',
      'property-name': '.gh-staff-property__name,.text-4127,.text-3782,.text-23,.text-3291,.text-3538',
      'property-meta': '.gh-staff-property__meta,.text-4128,.text-3783,.text-24,.text-3292,.text-3539',
      user: '.gh-staff-user,[class^="staff-profile-"]'
    };
    Object.keys(parts).forEach(function (part) {
      var element = side.querySelector(parts[part]);
      if (element) element.setAttribute('data-sidebar-part', part);
    });
  }

}new MutationObserver(apply).observe(document.documentElement,{childList:true,subtree:true});apply();})();