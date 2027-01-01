from django.contrib import admin, messages

from .models import Cart, Order, OrderItem


@admin.register(Cart)
class CartAdmin(admin.ModelAdmin):
    list_display = ['user', 'product', 'count', 'total_price']
    list_select_related = ['user', 'product']
    raw_id_fields = ['user', 'product']


class OrderItemInline(admin.TabularInline):
    model = OrderItem
    extra = 0
    can_delete = False
    readonly_fields = ['product', 'title', 'price', 'count', 'total_price']

    def has_add_permission(self, request, obj=None):
        return False


@admin.register(Order)
class OrderAdmin(admin.ModelAdmin):
    list_display = ['id', 'user', 'full_name', 'city', 'total_price', 'status', 'create_at']
    list_filter = ['status', 'create_at']
    list_select_related = ['user']
    search_fields = ['=id', 'full_name', 'phone', 'user__username']
    # The status is changed with the actions, because canceling also refills the stock
    readonly_fields = ['user', 'status', 'total_price', 'create_at']
    inlines = [OrderItemInline]
    actions = ['mark_sent', 'mark_delivered', 'cancel_orders']

    def has_add_permission(self, request):
        return False

    @admin.action(description='Mark pending orders as sent')
    def mark_sent(self, request, queryset):
        changed = queryset.filter(status=Order.Status.PENDING).update(status=Order.Status.SENT)
        self.message_user(request, f'{changed} orders were sent.')

    @admin.action(description='Mark sent orders as delivered')
    def mark_delivered(self, request, queryset):
        changed = queryset.filter(status=Order.Status.SENT).update(status=Order.Status.DELIVERED)
        self.message_user(request, f'{changed} orders were delivered.')

    @admin.action(description='Cancel pending orders and refill the stock')
    def cancel_orders(self, request, queryset):
        changed = sum(order.cancel() for order in queryset)
        self.message_user(request, f'{changed} orders were canceled.',
                          messages.SUCCESS if changed else messages.WARNING)
