from django.contrib import admin
from mptt.admin import DraggableMPTTAdmin

from .models import Category, Comment, Images, Price, Product, Property, Rating, Slider, thumbnail


@admin.display(description='image')
def image_tag(obj):
    return thumbnail(obj.image)


@admin.register(Slider)
class SliderAdmin(admin.ModelAdmin):
    list_display = ['name', 'product', image_tag]
    list_select_related = ['product']
    raw_id_fields = ['product']
    readonly_fields = [image_tag]


@admin.register(Category)
class CategoryAdmin(DraggableMPTTAdmin):
    mptt_indent_field = 'title'
    list_display = ['tree_actions', 'indented_title', 'status', 'related_products_count',
                    'related_products_cumulative_count']
    list_display_links = ['indented_title']
    prepopulated_fields = {'slug': ('title',)}

    def get_queryset(self, request):
        queryset = super().get_queryset(request)
        queryset = Category.objects.add_related_count(
            queryset, Product, 'category', 'products_cumulative_count', cumulative=True)
        return Category.objects.add_related_count(
            queryset, Product, 'category', 'products_count', cumulative=False)

    @admin.display(description='Products of this category')
    def related_products_count(self, instance):
        return instance.products_count

    @admin.display(description='Products in the tree')
    def related_products_cumulative_count(self, instance):
        return instance.products_cumulative_count


class ProductImageInline(admin.TabularInline):
    model = Images
    extra = 1


class PropertyInline(admin.TabularInline):
    model = Property
    extra = 1


class RatingInline(admin.TabularInline):
    model = Rating
    extra = 1


@admin.register(Product)
class ProductAdmin(admin.ModelAdmin):
    list_display = ['title', 'category', 'price', 'offer', 'amount', 'amazing', 'status', image_tag]
    list_filter = ['category', 'status', 'amazing']
    list_editable = ['price', 'offer', 'amount', 'amazing', 'status']
    list_select_related = ['category']
    search_fields = ['title', 'keywords']
    readonly_fields = [image_tag, 'score']
    inlines = [ProductImageInline, PropertyInline, RatingInline]
    prepopulated_fields = {'slug': ('title',)}


@admin.register(Price)
class PriceAdmin(admin.ModelAdmin):
    list_display = ['product', 'price', 'create_at']
    list_filter = ['product']


@admin.register(Comment)
class CommentAdmin(admin.ModelAdmin):
    list_display = ['product', 'user', 'score', 'text', 'approved', 'update_at']
    list_editable = ['approved']
    list_filter = ['approved', 'score']
    search_fields = ['text', 'user__username', 'product__title']
    raw_id_fields = ['user', 'product']
