
var $controller_map = $("[data-cmp-is='map-module']");
const self = this;
var map;
var marker;
var infowindow;
if ($controller_map.length > 0) {


	// Mount Country list on load of page
	$(document).ready(() => {
		this.mountCountriesList();
	});



	// Function to toggle de info panel of the countries.
	function toggleInfo(e) {
		let $info = $controller_map.find(".cmp-map-module__countries--info");
		let $countriesList = $controller_map.find(".cmp-map-module__countries--list");
		let $countriesTitle = $controller_map.find(".cmp-map-module__countries--title");

		$info.toggleClass('--open');
		$countriesList.toggleClass('--close');
		$countriesTitle.toggleClass('--close');
	}


	//Function to mount Country List
	function mountCountriesList() {
		const BASE_URL = '/api/assets/enel-mx/content-fragment/countries.json?offset=0&limit=50';
		var countries = { countries: [] };
		const langSelect = $('#header-language').find('.cmp-languagenavigation__dropbtn').data('lang');

		$.ajax({
			type: "GET",
			url: BASE_URL,
			dataType: 'json',
			success: function (data) {
				$(data.entities).each(function (i, el) {
					countries.countries.push({
						"image": langSelect === 'en' && el.properties.elements.image.variations.en ? el.properties.elements.image.variations.en.value : el.properties.elements.image.value,
						"name": langSelect === 'en' && el.properties.elements.name.variations.en ? el.properties.elements.name.variations.en.value : el.properties.elements.name.value,
						"description": langSelect === 'en' && el.properties.elements.description.variations.en ? el.properties.elements.description.variations.en.value : el.properties.elements.description.value,
						"lat": langSelect === 'en' && el.properties.elements.lat.variations.en ? el.properties.elements.lat.variations.en.value : el.properties.elements.lat.value,
						"long": langSelect === 'en' && el.properties.elements.long.variations.en ? el.properties.elements.long.variations.en.value : el.properties.elements.long.value,
						"mw": langSelect === 'en' && el.properties.elements.mw.variations.en ? el.properties.elements.mw.variations.en.value : el.properties.elements.mw.value,
						"gwh": langSelect === 'en' && el.properties.elements.gwh.variations.en ? el.properties.elements.gwh.variations.en.value : el.properties.elements.gwh.value,
						"noc": langSelect === 'en' && el.properties.elements.noc.variations.en ? el.properties.elements.noc.variations.en.value : el.properties.elements.noc.value,
						"links": langSelect === 'en' && el.properties.elements.links.variations.en ? el.properties.elements.links.variations.en.value : el.properties.elements.links.value
					});
				});

			}
		}).done(() => {

			//Ordering itens
			countries.countries = countries.countries.sort(this.orderCountryByName);

			//desktop
			let countriesTemplate = $("#cmp-map-module__countries--item").html();
			let compiledCountriesTemplate = Handlebars.compile(countriesTemplate);
			let $countriesList = $(".cmp-map-module__countries--list");
			$countriesList.html(compiledCountriesTemplate(countries));
			//mobile
			let countriesMobileTemplate = $("#cmp-map-module__content--mobile__select--input--options").html();
			let compiledCountriesMobileTemplate = Handlebars.compile(countriesMobileTemplate);
			let $countriesMobileList = $(".cmp-map-module__content--mobile__select--input");
			$countriesMobileList.html(compiledCountriesMobileTemplate(countries));

		}).then(() => {
			let $item = $controller_map.find(".cmp-map-module__countries--item a");
			$item.click((e) => {
				e.preventDefault();
				this.toggleInfo();
				this.mountInfo(e);
			})
			$item.mouseenter((e) => {
				this.centerMapOnHover(e);
			});
			$item.mouseleave(() => {
				infowindow.close();
			});

			let $mobileItem = $controller_map.find(".cmp-map-module__content--mobile__select--input");
			$mobileItem.change(function () {
				self.mountInfoMobile($('option:selected', this));
			})

			$mobileItem.prepend(
				`<option value="" selected disabled hidden>${langSelect === "es" ? "Selecciona un país" : "Select a country"}</option>`
			);

			this.initMap();

		});

	}

	//Function to mount Info 
	function mountInfo(e) {

		let info = {
			image: e.currentTarget.getAttribute('data-image'),
			name: e.currentTarget.getAttribute('data-name'),
			description: e.currentTarget.getAttribute('data-description'),
			mw: e.currentTarget.getAttribute('data-mw'),
			gwh: e.currentTarget.getAttribute('data-gwh'),
			noc: e.currentTarget.getAttribute('data-noc'),
			links: e.currentTarget.getAttribute('data-links')
		};

		let infoTemplate =
			'<div class="cmp-map-module__countries--info--close" onclick="toggleInfo()"></div>' +
			'<div class="cmp-map-module__countries--info__content">' +
			`<div class="cmp-map-module__countries--info__content--image" style="background-image: url('${info.image}')"></div>` +
			'<div class="cmp-map-module__countries--info__content--title">' +
			`<h2>${info.name}</h2>` +
			"</div>" +
			'<div class="cmp-map-module__countries--info__content--description">' +
			`${info.description}` +
			"</div>" +
			'<div class="cmp-map-module__countries--info__content--data">' +
			'<ul class="cmp-map-module__countries--info__content--data-list">' +
			`<li class="cmp-map-module__countries--info__content--data-list--item ${!info.mw ? 'hide' : ''}">Capacidad instalada neta en MW: <span>${info.mw}</span></li>` +
			`<li class="cmp-map-module__countries--info__content--data-list--item ${!info.gwh ? 'hide' : ''}">Producción en GWh: <span>${info.gwh}</span></li>` +
			`<li class="cmp-map-module__countries--info__content--data-list--item ${!info.noc ? 'hide' : ''}">Número de clientes: <span>${info.noc}</span></li>` +
			"</ul>" +
			"</div>" +
			'<div class="cmp-map-module__countries--info__content--links"' +
			`${info.links}` +
			'</div>' +
			'</div>';

		let $infoContent = $(".cmp-map-module__countries--info");
		$infoContent.html(infoTemplate);



	}

	function mountInfoMobile(e) {

		let info = {
			image: e.data('image'),
			name: e.data('name'),
			description: e.data('description'),
			mw: e.data('mw'),
			gwh: e.data('gwh'),
			noc: e.data('noc'),
			links: e.data('links')
		};

		//mobile Template Info
		let infoTemplateMobile =
			'<div class="cmp-map-module__content--mobile__info__content">' +
			`<div class="cmp-map-module__content--mobile__info__content--image" style="background-image: url('${info.image}')"></div>` +
			'<div class="cmp-map-module__content--mobile__info__content--title">' +
			`<h2>${info.name}</h2>` +
			'</div>' +
			'<div class="cmp-map-module__content--mobile__info__content--description">' +
			`${info.description}` +
			'</div>' +
			'<div class="cmp-map-module__content--mobile__info__content--data">' +
			'<ul class="cmp-map-module__content--mobile__info__content--data-list">' +
			`<li class="cmp-map-module__content--mobile__info__content--data-list--item">Capacidad instalada neta en MW: <span>${info.mw}</span></li>` +
			`<li class="cmp-map-module__content--mobile__info__content--data-list--item">Producción en GWh: <span>${info.gwh}</span></li>` +
			`<li class="cmp-map-module__content--mobile__info__content--data-list--item">Número de clientes: <span>${info.noc}</span></li>` +
			'</ul>' +
			'</div>' +
			'<div class="cmp-map-module__content--mobile__info__content--links">' +
			`${info.links}` +
			'</div>' +
			'</div>';

		let $infoContentMobile = $(".cmp-map-module__content--mobile__info");
		$infoContentMobile.html(infoTemplateMobile);
	}

	//Function to mount Info 
	function mountInfoMarker(e) {

		let info = {
			image: e[0].dataset.image,
			name: e[0].dataset.name,
			description: e[0].dataset.description,
			mw: e[0].dataset.mw,
			gwh: e[0].dataset.gwh,
			noc: e[0].dataset.noc,
			links: e[0].dataset.links
		};

		let infoTemplate =
			'<div class="cmp-map-module__countries--info--close" onclick="toggleInfo()"></div>' +
			'<div class="cmp-map-module__countries--info__content">' +
			`<div class="cmp-map-module__countries--info__content--image" style="background-image: url('${info.image}')"></div>` +
			'<div class="cmp-map-module__countries--info__content--title">' +
			`<h2>${info.name}</h2>` +
			"</div>" +
			'<div class="cmp-map-module__countries--info__content--description">' +
			`${info.description}` +
			"</div>" +
			'<div class="cmp-map-module__countries--info__content--data">' +
			'<ul class="cmp-map-module__countries--info__content--data-list">' +
			`<li class="cmp-map-module__countries--info__content--data-list--item ${!info.mw ? 'hide' : ''}">Capacidad instalada neta en MW: <span>${info.mw}</span></li>` +
			`<li class="cmp-map-module__countries--info__content--data-list--item ${!info.gwh ? 'hide' : ''}">Producción en GWh: <span>${info.gwh}</span></li>` +
			`<li class="cmp-map-module__countries--info__content--data-list--item ${!info.noc ? 'hide' : ''}">Número de clientes: <span>${info.noc}</span></li>` +
			"</ul>" +
			"</div>" +
			'<div class="cmp-map-module__countries--info__content--links"' +
			`${info.links}` +
			'</div>' +
			'</div>';

		let $infoContent = $(".cmp-map-module__countries--info");
		$infoContent.html(infoTemplate);



	}

	//Function to Order Country List by name
	function orderCountryByName(a, b) {
		// Use toUpperCase() to ignore character casing
		const x = a.name.toUpperCase();
		const y = b.name.toUpperCase();

		let comparison = 0;
		if (x > y) {
			comparison = 1;
		} else if (x < y) {
			comparison = -1;
		}
		return comparison;
	}

	function initMap() {

		map = new google.maps.Map(document.getElementById("map"), {
			center: { lat: 20.8808126, lng: 3.9378185 },
			zoom: 2.3,
			mapId: 'e42cdd102d455b59',
			zoomControl: true,
			zoomControlOptions: {
				position: google.maps.ControlPosition.TOP_RIGHT,
			},
			scaleControl: false,
			streetViewControl: false,
			mapTypeControl: false,
			fullscreenControl: false,
		});

		this.insertMakersOnMap();
	}

	function insertMakersOnMap() {
		const $countryList = $controller_map.find(".cmp-map-module__countries--item");

		let $info = $controller_map.find(".cmp-map-module__countries--info");
		let $countriesList = $controller_map.find(".cmp-map-module__countries--list");
		let $countriesTitle = $controller_map.find(".cmp-map-module__countries--title");


		const icon = {
			url: '/etc.clientlibs/enel-mx/clientlibs/clientlib-site/resources/images/markermap.png', // url
			scaledSize: new google.maps.Size(13, 19),
			origin: new google.maps.Point(0, 0), // origin
			anchor: new google.maps.Point(0, 0) // anchor
		};

		$countryList.each(function () {
			let infowindow = new google.maps.InfoWindow({
				content: $(this).find('a').data('name'),
			});

			const marker = new google.maps.Marker({
				position: new google.maps.LatLng(parseFloat($(this).find('a').data('lat')), parseFloat($(this).find('a').data('long'))),
				icon: icon,
				map: map
			});

			// marker.addListener("mouseover", () => {
			// 	infowindow.open({
			// 		anchor: marker,
			// 		map,
			// 		shouldFocus: false,
			// 	});
			// });

			// marker.addListener("mouseout", () => {
			// 	infowindow.close();
			// });

			marker.addListener("click", () => {
				mountInfoMarker($(`.cmp-map-module__countries--item > a[data-name="${infowindow.content}"]`));
				centerMapOnHoverMarker($(`.cmp-map-module__countries--item > a[data-name="${infowindow.content}"]`));
				$info.addClass('--open');
				$countriesList.addClass('--close');
				$countriesTitle.addClass('--close');
				
			});

		});
	}

	function centerMapOnHover(e) {

		const lat = parseFloat(e.currentTarget.getAttribute('data-lat'));
		const long = parseFloat(e.currentTarget.getAttribute('data-long'));
		const name = e.currentTarget.getAttribute('data-name');
		const zoom = 5;

		map.setCenter(new google.maps.LatLng(lat, long));
		map.setZoom(zoom);

		infowindow = new google.maps.InfoWindow({
			content: name
		});
		infowindow.setPosition(new google.maps.LatLng((lat + .2), (long + .2)));
		infowindow.open(map);
	}

	function centerMapOnHoverMarker(e) {

		const lat = parseFloat(e[0].dataset.lat);
		const long = parseFloat(e[0].dataset.long);
		const name = e[0].dataset.name;
		const zoom = 5;

		map.setCenter(new google.maps.LatLng(lat, long));
		map.setZoom(zoom);

		if(infowindow) {
			infowindow.close();
		}

		infowindow = new google.maps.InfoWindow({
			content: name
		});
		infowindow.setPosition(new google.maps.LatLng((lat + .2), (long + .2)));
		infowindow.open(map);
	}
}
