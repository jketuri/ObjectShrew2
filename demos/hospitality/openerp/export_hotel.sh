psql openerp -c "select amenity_rate,rcateg_id,room_categ_id from hotel_room_amenities" -A -F , --pset footer > hotel.room_amenities.csv;
psql openerp -c "select order_id,checkin_date,checkout_date from hotel_folio" -A -F , --pset footer > hotel.folio.csv;
psql openerp -c "select checkin_date,folio_id,order_line_id,checkout_date from hotel_folio_line" -A -F , --pset footer > hotel_folio.line.csv;
psql openerp -c "select folio_id,service_line_id from hotel_service_line" -A -F , --pset footer > hotel_service.line.csv;
psql openerp -c "select childs,adults,checkin,partner_order_id,shop_id,partner_invoice_id,date_order,partner_id,reservation_no,dummy,partner_shipping_id,state,pricelist_id,checkout from hotel_reservation" -A -F , --pset footer > hotel.reservation.csv;
psql openerp -c "select line_id,categ_id from hotel_reservation_line" -A -F , --pset footer > hotel_reservation.line.csv;
psql openerp -c "select h_id from h_activity" -A -F , --pset footer > h.activity.csv;
psql openerp -c "select room_no,clean_type,current_date,state,inspect_date_time,inspector,quality from hotel_housekeeping" -A -F , --pset footer > hotel.housekeeping.csv;
psql openerp -c "select a_list,dirty,clean,housekeeper,clean_start_time,activity_name,clean_end_time from hotel_housekeeping_activities" -A -F , --pset footer > hotel.housekeeping.activities.csv;
psql openerp -c "select end_date,room_no,partner_address_id,state,cname,reservation_id from hotel_restaurant_reservation" -A -F , --pset footer > hotel.restaurant.reservation.csv;
psql openerp -c "select kot_date,room_no,w_name,orderno,resno from hotel_restaurant_kitchen_order_tickets" -A -F , --pset footer > hotel.restaurant.kitchen.order.tickets.csv;
psql openerp -c "select room_no,order_no,tax,o_date,waiter_name from hotel_restaurant_order" -A -F , --pset footer > hotel.restaurant.order.csv;
psql openerp -c "select date1,waitername,tax,reservationno,order_number from hotel_reservation_order" -A -F , --pset footer > hotel.reservation.order.csv;
psql openerp -c "select o_list,item_qty,name,o_l,kot_order_list,item_rate from hotel_restaurant_order_list" -A -F , --pset footer > hotel.restaurant.order.list.csv;


